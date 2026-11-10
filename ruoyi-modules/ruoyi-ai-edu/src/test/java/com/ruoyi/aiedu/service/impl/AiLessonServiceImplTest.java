package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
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
import org.springframework.transaction.TransactionStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionTemplate;

import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiLessonGenerateDTO;
import com.ruoyi.aiedu.domain.vo.AiLessonGenerateVO;
import com.ruoyi.aiedu.mapper.AiLessonRecordMapper;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.aiedu.service.IAiQuotaService;

/**
 * AI 备课结构化生成单元测试。
 *
 * <p>覆盖「模型真实产出」与「兜底降级」两条路径：降级时必须打上 degraded 标记，
 * 否则模板文案会被当成 AI 结果写入 result_json。</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiLessonServiceImplTest {

    private static final Long USER_ID = 100L;

    private static final String STRUCTURED_JSON = "{"
            + "\"objectives\":[\"1. 能说出分数的意义\",\"能结合图形表示分数\",\"体会分数与生活的联系\"],"
            + "\"keyPoints\":[\"教学重点：理解单位“1”\",\"教学难点：在情境中表达分数\"],"
            + "\"process\":["
            + "{\"stage\":\"导入激趣\",\"minutes\":8,\"detail\":\"用分月饼情境引入分数\"},"
            + "{\"stage\":\"新知建构\",\"minutes\":15,\"detail\":\"折纸表示二分之一并板书\"},"
            + "{\"stage\":\"分层练习\",\"minutes\":12,\"detail\":\"基础题巩固、提升题迁移\"},"
            + "{\"stage\":\"课堂总结\",\"minutes\":5,\"detail\":\"学生复述收获\"}],"
            + "\"homework\":[\"完成课本第3题\",\"记录一个生活中的分数\"],"
            + "\"advice\":\"引导学生用自己的话说出分数的意义，并用一道迁移题当堂检测。\"}";

    @Mock
    private AiLessonRecordMapper lessonRecordMapper;
    @Mock
    private IAiModelClient aiModelClient;
    @Mock
    private IAiQuotaService aiQuotaService;
    @Mock
    private TransactionTemplate transactionTemplate;

    private AiLessonServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiLessonServiceImpl();
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        ReflectionTestUtils.setField(service, "lessonRecordMapper", lessonRecordMapper);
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
    @DisplayName("模型正常返回时，教案各环节全部来自模型且不标记降级")
    void usesStructuredModelOutput() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn(STRUCTURED_JSON);

        AiLessonGenerateVO result = service.generate(USER_ID, "teacher", dto());

        assertThat(result.getDegraded()).isFalse();
        assertThat(result.getDegradedReason()).isNull();
        assertThat(result.getObjectives()).containsExactly("能说出分数的意义", "能结合图形表示分数", "体会分数与生活的联系");
        assertThat(result.getKeyPoints()).containsExactly("教学重点：理解单位“1”", "教学难点：在情境中表达分数");
        assertThat(result.getProcess()).hasSize(4);
        assertThat(result.getProcess().get(0).getStage()).isEqualTo("导入激趣");
        // 课后任务最后一项是课堂总结建议（沿用既有展示结构）
        assertThat(result.getHomework()).hasSize(3);
        assertThat(result.getHomework().get(2)).contains("迁移题");
        verify(lessonRecordMapper).insertAiLessonRecord(any());
        verify(aiQuotaService).consumeQuota(eq(USER_ID), eq(AiQuotaType.LESSON), eq("teacher"));
    }

    @Test
    @DisplayName("各环节时长与课时不一致时按比例调整到课时总数")
    void rescalesProcessMinutesToDuration() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn(
                STRUCTURED_JSON.replace("\"minutes\":8", "\"minutes\":40")
                        .replace("\"minutes\":15", "\"minutes\":60")
                        .replace("\"minutes\":12", "\"minutes\":50")
                        .replace("\"minutes\":5", "\"minutes\":30"));

        AiLessonGenerateVO result = service.generate(USER_ID, "teacher", dto());

        int total = result.getProcess().stream().mapToInt(item -> item.getMinutes()).sum();
        assertThat(total).isEqualTo(40);
        assertThat(result.getDegraded()).isFalse();
    }

    @Test
    @DisplayName("AI 不可用时回落到内置模板并标记降级")
    void fallsBackWhenAiUnavailable() {
        when(aiModelClient.isAvailable()).thenReturn(false);

        AiLessonGenerateVO result = service.generate(USER_ID, "teacher", dto());

        assertThat(result.getDegraded()).isTrue();
        assertThat(result.getDegradedReason()).contains("内置模板");
        assertThat(result.getObjectives()).hasSize(3);
        assertThat(result.getProcess()).hasSize(4);
        verify(aiModelClient, never()).complete(anyString(), anyString(), anyString());
        verify(aiQuotaService).consumeQuota(eq(USER_ID), eq(AiQuotaType.LESSON), eq("teacher"));
    }

    @Test
    @DisplayName("模型返回非 JSON 时回落模板并标记降级")
    void fallsBackWhenModelReturnsNonJson() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn("抱歉，我无法完成该请求。");

        AiLessonGenerateVO result = service.generate(USER_ID, "teacher", dto());

        assertThat(result.getDegraded()).isTrue();
        assertThat(result.getDegradedReason()).contains("格式");
    }

    @Test
    @DisplayName("模型返回的环节不足 3 个时视为不可用")
    void fallsBackWhenProcessIncomplete() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn("{"
                + "\"objectives\":[\"目标一\",\"目标二\"],"
                + "\"keyPoints\":[\"重点\",\"难点\"],"
                + "\"process\":[{\"stage\":\"导入\",\"minutes\":10,\"detail\":\"引入\"},"
                + "{\"stage\":\"总结\",\"minutes\":10,\"detail\":\"小结\"}],"
                + "\"homework\":[\"作业\"],\"advice\":\"建议\"}");

        AiLessonGenerateVO result = service.generate(USER_ID, "teacher", dto());

        assertThat(result.getDegraded()).isTrue();
        assertThat(result.getProcess()).hasSize(4);
    }

    @Test
    @DisplayName("Markdown 代码块包裹的 JSON 也能解析")
    void parsesJsonInsideCodeFence() {
        when(aiModelClient.isAvailable()).thenReturn(true);
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn("```json\n" + STRUCTURED_JSON + "\n```");

        AiLessonGenerateVO result = service.generate(USER_ID, "teacher", dto());

        assertThat(result.getDegraded()).isFalse();
        assertThat((List<?>) result.getObjectives()).hasSize(3);
    }

    private AiLessonGenerateDTO dto() {
        AiLessonGenerateDTO dto = new AiLessonGenerateDTO();
        dto.setGrade("三年级");
        dto.setSubject("数学");
        dto.setLessonTitle("分数的意义");
        dto.setDuration(40);
        dto.setStyle("启发互动");
        dto.setFocusText("学生已掌握平均分概念，但对单位“1”容易混淆。");
        return dto;
    }
}
