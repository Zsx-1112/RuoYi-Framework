package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiModelProperties;
import com.ruoyi.common.core.exception.ServiceException;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * AI 客户端流式调用单元测试。
 *
 * <p>回归两处问题：流被截断时半截回答被当作完整结果返回并入库；
 * 已吐出部分正文后中断又拼接完整兜底文案，客户端看到"半段真话+套话"。
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiModelClientStreamTest {

    @Mock
    private AiModelProperties properties;
    @Mock
    private RestTemplate aiRestTemplate;

    @InjectMocks
    private AiModelClientImpl client;

    @BeforeEach
    void setUp() {
        // 必须用真实 ObjectMapper：mock 会返回 null 导致 readTree 后 NPE
        ReflectionTestUtils.setField(client, "objectMapper", new ObjectMapper());
        when(properties.isEnabled()).thenReturn(true);
        when(properties.getApiKey()).thenReturn("test-key");
        when(properties.getApiMode()).thenReturn("responses");
        // baseUrl 置空：resolveRequestUrl 会走默认端点分支，测试不关心 URL
        when(properties.getBaseUrl()).thenReturn(null);
    }

    @Test
    @DisplayName("正常收到 [DONE] 时返回完整文本")
    void completedStreamReturnsFullText() {
        stubResponse("data: {\"type\":\"response.output_text.delta\",\"delta\":\"你好\"}\n"
                + "data: {\"type\":\"response.output_text.delta\",\"delta\":\"世界\"}\n"
                + "data: [DONE]\n");

        List<String> deltas = new ArrayList<>();
        String text = client.streamComplete("s", "u", "兜底", deltas::add);

        assertThat(text).isEqualTo("你好世界");
        assertThat(deltas).containsExactly("你好", "世界");
    }

    @Test
    @DisplayName("流中途截断（有终止事件之外的异常）必须失败而不是返回半截答案")
    void truncatedStreamAfterDeltaMustThrowInsteadOfReturningPartial() {
        // 第二行是坏 JSON，读取时抛异常，模拟连接中断
        stubResponse("data: {\"type\":\"response.output_text.delta\",\"delta\":\"半截\"}\n"
                + "data: {broken\n");

        List<String> deltas = new ArrayList<>();
        assertThatThrownBy(() -> client.streamComplete("s", "u", "兜底", deltas::add))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("中断");

        // 已输出部分正文后绝不能把兜底文案接着吐给客户端
        assertThat(deltas).containsExactly("半截");
    }

    @Test
    @DisplayName("没有任何 delta 就失败时仍走本地兜底")
    void failureBeforeAnyDeltaStillFallsBack() {
        stubResponse("data: {broken\n");

        List<String> deltas = new ArrayList<>();
        String text = client.streamComplete("s", "u", "兜底", deltas::add);

        assertThat(text).isEqualTo("兜底");
        assertThat(deltas).containsExactly("兜底");
    }

    @Test
    @DisplayName("流自然结束但没有 [DONE] 视为失败，不再返回半截答案")
    void streamWithoutDoneMarkerFails() {
        stubResponse("data: {\"type\":\"response.output_text.delta\",\"delta\":\"半截\"}\n");

        List<String> deltas = new ArrayList<>();
        assertThatThrownBy(() -> client.streamComplete("s", "u", "兜底", deltas::add))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("中断");
        assertThat(deltas).containsExactly("半截");
    }

    @Test
    @DisplayName("上游显式 response.failed 事件不应被当成成功")
    void upstreamResponseFailedIsNotSuccess() {
        stubResponse("data: {\"type\":\"response.failed\",\"response\":{\"error\":\"boom\"}}\n"
                + "data: [DONE]\n");

        List<String> deltas = new ArrayList<>();
        String text = client.streamComplete("s", "u", "兜底", deltas::add);

        // 没有任何正文，最终只能返回兜底文案
        assertThat(text).isEqualTo("兜底");
        // response.failed 事件不产生 delta，不应有内容吐出
        assertThat(deltas).isEmpty();
    }

    private void stubResponse(String body) {
        ClientHttpResponse response = org.mockito.Mockito.mock(ClientHttpResponse.class);
        try {
            when(response.getBody()).thenReturn(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        stubResponseBody(response);
    }

    private void stubResponseBody(ClientHttpResponse response) {
        when(aiRestTemplate.execute(anyString(), any(HttpMethod.class), any(RequestCallback.class),
                any(ResponseExtractor.class))).thenAnswer(invocation -> {
            try {
                return invocation.<ResponseExtractor<Object>>getArgument(3).extractData(response);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        });
    }
}
