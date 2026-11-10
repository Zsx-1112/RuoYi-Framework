package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import com.ruoyi.aiedu.domain.AiQuestionBank;
import com.ruoyi.aiedu.domain.AiQuestionRecord;
import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiQuestionRegenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionSaveBankDTO;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.mapper.AiQuestionRecordMapper;
import com.ruoyi.aiedu.service.IAiModelClient;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * AI 出题的额度与题库幂等单元测试。
 *
 * <p>覆盖两个真实缺陷：重新生成真实调用模型却不扣额度；保存到题库重复插入导致成倍膨胀。</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiQuestionServiceImplTest {

    private static final Long USER_ID = 100L;
    private static final Long RECORD_ID = 200L;
    private static final Long BANK_ID = 300L;

    private static final String QUESTION_JSON = "[{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"下列哪项是分数？\","
            + "\"options\":[\"一半\",\"一个\",\"两个\",\"三个\"],\"answer\":\"A\",\"analysis\":\"一半表示整体的一部分。\"}]";

    @Mock
    private AiQuestionRecordMapper questionRecordMapper;
    @Mock
    private AiQuestionBankMapper questionBankMapper;
    @Mock
    private IAiModelClient aiModelClient;
    @Mock
    private IAiQuotaService aiQuotaService;
    @Mock
    private TransactionTemplate transactionTemplate;

    private AiQuestionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiQuestionServiceImpl();
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        ReflectionTestUtils.setField(service, "questionRecordMapper", questionRecordMapper);
        ReflectionTestUtils.setField(service, "questionBankMapper", questionBankMapper);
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
    @DisplayName("重新生成真实调用模型后扣减一次出题额度")
    void regenerateConsumesQuota() {
        when(questionRecordMapper.selectAiQuestionRecordByIdAndUser(RECORD_ID, USER_ID)).thenReturn(record());
        when(aiModelClient.complete(anyString(), anyString(), anyString())).thenReturn(
                "{\"type\":\"选择题\",\"difficulty\":2,\"content\":\"新题目\","
                        + "\"options\":[\"甲\",\"乙\",\"丙\",\"丁\"],\"answer\":\"B\",\"analysis\":\"解析\"}");

        service.regenerate(USER_ID, "teacher", regenDto());

        verify(aiQuotaService).assertQuotaAvailable(eq(USER_ID), eq(AiQuotaType.QUESTION), anyString());
        verify(aiQuotaService).consumeQuota(eq(USER_ID), eq(AiQuotaType.QUESTION), eq("teacher"));
        verify(questionRecordMapper).updateAiQuestionRecordResult(eq(RECORD_ID), eq(USER_ID), anyString(),
                eq("teacher"), any());
    }

    @Test
    @DisplayName("额度不足时不再调用模型")
    void regenerateStopsWhenQuotaExhausted() {
        when(questionRecordMapper.selectAiQuestionRecordByIdAndUser(RECORD_ID, USER_ID)).thenReturn(record());
        when(aiQuotaService.assertQuotaAvailable(any(), any(), any()))
                .thenThrow(new ServiceException("本月出题次数已用完，请升级会员后继续使用"));

        assertThatThrownBy(() -> service.regenerate(USER_ID, "teacher", regenDto()))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("本月出题次数已用完");
        verify(aiModelClient, never()).complete(anyString(), anyString(), anyString());
        verify(questionRecordMapper, never()).updateAiQuestionRecordResult(any(), any(), anyString(), any(), any());
    }

    @Test
    @DisplayName("重复保存到题库只更新已有题目，不重复插入")
    void saveBankIsIdempotent() {
        when(questionRecordMapper.selectAiQuestionRecordByIdAndUser(RECORD_ID, USER_ID)).thenReturn(twoQuestionRecord());
        AiQuestionBank existing = new AiQuestionBank();
        existing.setBankId(BANK_ID);
        existing.setQuestionIndex(1);
        when(questionBankMapper.selectByRecordIdAndUserId(RECORD_ID, USER_ID))
                .thenReturn(Collections.singletonList(existing));
        when(questionBankMapper.insertBatch(anyList())).thenReturn(1);
        when(questionBankMapper.countByUserId(USER_ID)).thenReturn(3);

        Map<String, Object> result = service.saveBank(USER_ID, "teacher", saveDto());

        assertThat(result.get("savedCount")).isEqualTo(1);
        assertThat(result.get("updatedCount")).isEqualTo(1);
        assertThat(result.get("bankCount")).isEqualTo(3);
        verify(questionBankMapper).updateQuestionJsonByBankId(eq(BANK_ID), eq(USER_ID), anyString());
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AiQuestionBank>> captor = ArgumentCaptor.forClass(List.class);
        verify(questionBankMapper).insertBatch(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).getQuestionIndex()).isEqualTo(2);
    }

    @Test
    @DisplayName("题目全部已入库时不再插入任何行")
    void saveBankSkipsInsertWhenAllSaved() {
        when(questionRecordMapper.selectAiQuestionRecordByIdAndUser(RECORD_ID, USER_ID)).thenReturn(record());
        AiQuestionBank existing = new AiQuestionBank();
        existing.setBankId(BANK_ID);
        existing.setQuestionIndex(1);
        when(questionBankMapper.selectByRecordIdAndUserId(RECORD_ID, USER_ID))
                .thenReturn(Collections.singletonList(existing));
        when(questionBankMapper.countByUserId(USER_ID)).thenReturn(1);

        Map<String, Object> result = service.saveBank(USER_ID, "teacher", saveDto());

        assertThat(result.get("savedCount")).isEqualTo(0);
        assertThat(result.get("updatedCount")).isEqualTo(1);
        verify(questionBankMapper, never()).insertBatch(anyList());
    }

    private AiQuestionRecord record() {
        AiQuestionRecord record = new AiQuestionRecord();
        record.setRecordId(RECORD_ID);
        record.setGrade("三年级");
        record.setSubject("数学");
        record.setDifficulty(2);
        record.setTypesJson("[\"选择题\"]");
        record.setSourceText("分数的材料");
        record.setResultJson(QUESTION_JSON);
        return record;
    }

    private AiQuestionRecord twoQuestionRecord() {
        AiQuestionRecord record = record();
        record.setResultJson("[{\"type\":\"选择题\",\"content\":\"第一题\",\"options\":[\"A. 甲\",\"B. 乙\",\"C. 丙\",\"D. 丁\"],"
                + "\"answer\":\"A\",\"analysis\":\"解析一\"},{\"type\":\"选择题\",\"content\":\"第二题\","
                + "\"options\":[\"A. 甲\",\"B. 乙\",\"C. 丙\",\"D. 丁\"],\"answer\":\"B\",\"analysis\":\"解析二\"}]");
        return record;
    }

    private AiQuestionRegenerateDTO regenDto() {
        AiQuestionRegenerateDTO dto = new AiQuestionRegenerateDTO();
        dto.setRecordId(RECORD_ID);
        dto.setQuestionIndex(0);
        return dto;
    }

    private AiQuestionSaveBankDTO saveDto() {
        AiQuestionSaveBankDTO dto = new AiQuestionSaveBankDTO();
        dto.setRecordId(RECORD_ID);
        return dto;
    }
}
