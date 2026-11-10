package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.function.Consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiEssayCorrectDTO;
import com.ruoyi.aiedu.domain.vo.AiEssayResultVO;
import com.ruoyi.aiedu.mapper.AiEssayRecordMapper;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.aiedu.service.IAiQuotaService;

/**
 * AI 作文 rubric 评分单元测试。
 *
 * <p>覆盖模型评分、越界分数裁剪与规则兜底三条路径；兜底时必须打 degraded 标记。</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiEssayServiceImplTest {

    private static final Long USER_ID = 100L;

    private static final String RUBRIC_JSON = "{"
            + "\"content\":32,\"language\":28,\"structure\":16,"
            + "\"highlights\":\"围绕“第一次做饭”展开，动作描写有画面感。\","
            + "\"suggestion\":\"建议减少重复用词，结尾补充自己的感受。\","
            + "\"problems\":["
            + "{\"pos\":\"第二段\",\"type\":\"用词重复\",\"issue\":\"“开心”出现三次\",\"fix\":\"可替换为“兴奋”“雀跃”\"},"
            + "{\"pos\":\"结尾\",\"type\":\"内容单薄\",\"issue\":\"结尾只写了结果\",\"fix\":\"补一句自己的收获\"}]}";

    @Mock
    private AiEssayRecordMapper essayRecordMapper;
    @Mock
    private IAiModelClient aiModelClient;
    @Mock
    private IAiQuotaService aiQuotaService;
    @Mock
    private TransactionTemplate transactionTemplate;

    private AiEssayServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiEssayServiceImpl();
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        ReflectionTestUtils.setField(service, "essayRecordMapper", essayRecordMapper);
        ReflectionTestUtils.setField(service, "aiModelClient", aiModelClient);
        ReflectionTestUtils.setField(service, "aiQuotaService", aiQuotaService);
        ReflectionTestUtils.setField(service, "transactionTemplate", transactionTemplate);
        lenient().doAnswer(invocation -> {
            Consumer<TransactionStatus> action = invocation.getArgument(0);
            action.accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());
    }

    @Test
    @DisplayName("模型返回 rubric 时按三项合计计分，问题与点评来自模型")
    void usesModelRubric() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn(RUBRIC_JSON);

        AiEssayResultVO result = service.correct(USER_ID, "teacher", dto("三年级"));

        assertThat(result.getDegraded()).isFalse();
        assertThat(result.getTotal()).isEqualTo(76);
        assertThat(result.getDetail().getContent()).isEqualTo(32);
        assertThat(result.getDetail().getLanguage()).isEqualTo(28);
        assertThat(result.getDetail().getStructure()).isEqualTo(16);
        assertThat(result.getProblems()).hasSize(2);
        assertThat(result.getProblems().get(0).getPos()).isEqualTo("第二段");
        assertThat(result.getHighlights()).contains("动作描写");
        verify(essayRecordMapper).insertAiEssayRecord(any());
        verify(aiQuotaService).consumeQuota(eq(USER_ID), eq(AiQuotaType.ESSAY), eq("teacher"));
    }

    @Test
    @DisplayName("模型给出的分数越界时裁剪到分项满分")
    void clampsScoresToRubricRange() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString()))
                .thenReturn(RUBRIC_JSON.replace("\"content\":32", "\"content\":90")
                        .replace("\"language\":28", "\"language\":-5")
                        .replace("\"structure\":16", "\"structure\":25"));

        AiEssayResultVO result = service.correct(USER_ID, "teacher", dto("三年级"));

        assertThat(result.getDetail().getContent()).isEqualTo(40);
        assertThat(result.getDetail().getLanguage()).isZero();
        assertThat(result.getDetail().getStructure()).isEqualTo(20);
        assertThat(result.getTotal()).isEqualTo(60);
    }

    @Test
    @DisplayName("AI 不可用时按规则评分并标记降级")
    void fallsBackToHeuristicWhenAiUnavailable() {
        when(aiModelClient.isAvailable()).thenReturn(false);

        AiEssayResultVO result = service.correct(USER_ID, "teacher", dto("三年级"));

        assertThat(result.getDegraded()).isTrue();
        assertThat(result.getDegradedReason()).contains("规则");
        assertThat(result.getTotal()).isBetween(58, 100);
        assertThat(result.getProblems()).isNotEmpty();
        verify(aiModelClient, never()).complete(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("模型返回缺少点评时视为无效并降级")
    void fallsBackWhenReviewMissing() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString()))
                .thenReturn("{\"content\":30,\"language\":26,\"structure\":14}");

        AiEssayResultVO result = service.correct(USER_ID, "teacher", dto("三年级"));

        assertThat(result.getDegraded()).isTrue();
    }

    private AiEssayCorrectDTO dto(String grade) {
        AiEssayCorrectDTO dto = new AiEssayCorrectDTO();
        dto.setName("小明");
        dto.setGrade(grade);
        dto.setType("记叙文");
        dto.setText("今天是我第一次做饭。妈妈在旁边看着我，我先把西红柿洗干净，再把它切成小块。"
                + "油热了以后，我把鸡蛋倒进锅里，锅里发出滋滋的响声。我有点害怕，"
                + "但是在妈妈的鼓励下，我还是把菜炒好了。吃饭的时候，爸爸妈妈都说很好吃，"
                + "我心里特别开心。这次做饭让我明白，只要认真去做，很多事情都能做好。");
        return dto;
    }
}
