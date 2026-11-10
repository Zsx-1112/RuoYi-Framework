package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiWarningRecord;
import com.ruoyi.aiedu.domain.AiWarningRule;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiWarningRecordMapper;
import com.ruoyi.aiedu.mapper.AiWarningRuleMapper;
import com.ruoyi.aiedu.service.IAiTeacherNotifyService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 预警扫描：班级状态过滤、手动触发权限、去重与推送。
 */
@ExtendWith(MockitoExtension.class)
class AiWarningCheckerServiceImplTest {

    private static final Long CLASS_ID = 7L;
    private static final Long TEACHER_ID = 99L;
    private static final Long STUDENT_ID = 42L;

    @Mock
    private AiWarningRuleMapper ruleMapper;
    @Mock
    private AiWarningRecordMapper recordMapper;
    @Mock
    private AiClassMapper classMapper;
    @Mock
    private IAiTeacherNotifyService notifyService;

    @InjectMocks
    private AiWarningCheckerServiceImpl service;

    @Test
    void scanAllClassesSkipsDismissedClass() {
        when(ruleMapper.selectAllEnabled()).thenReturn(List.of(rule("SCORE_LOW")));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz(0));

        assertThat(service.scanAllClasses()).isZero();
        verify(ruleMapper, never()).selectEnabledByClassId(anyLong());
    }

    @Test
    void scanManuallyRejectsForeignClass() {
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz(1));

        assertThatThrownBy(() -> service.scanManually(123L, CLASS_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权扫描");
        verify(ruleMapper, never()).selectEnabledByClassId(anyLong());
    }

    @Test
    void scanManuallyWithoutClassScansOwnClasses() {
        when(classMapper.selectByTeacherUserId(TEACHER_ID)).thenReturn(List.of(clazz(1)));
        when(ruleMapper.selectEnabledByClassId(CLASS_ID)).thenReturn(List.of());

        assertThat(service.scanManually(TEACHER_ID, null)).isZero();
        verify(classMapper).selectByTeacherUserId(TEACHER_ID);
    }

    @Test
    void scanClassGeneratesWarningAndPushesEvent() {
        when(ruleMapper.selectEnabledByClassId(CLASS_ID)).thenReturn(List.of(rule("SCORE_LOW")));
        when(recordMapper.scanLowScore(eq(CLASS_ID), any())).thenReturn(List.of(
                Map.of("studentUserId", STUDENT_ID, "avgScore", 35.0)));
        when(recordMapper.countRecentByRule(eq(CLASS_ID), eq("SCORE_LOW"), eq(STUDENT_ID), any()))
                .thenReturn(0);

        int generated = service.scanClass(CLASS_ID, TEACHER_ID);

        assertThat(generated).isEqualTo(1);
        verify(recordMapper).insertAiWarningRecord(any(AiWarningRecord.class));
        verify(notifyService).publish(eq(TEACHER_ID), eq(IAiTeacherNotifyService.EVENT_WARNING), any());
    }

    @Test
    void scanClassSuppressesDuplicateWithinWindow() {
        when(ruleMapper.selectEnabledByClassId(CLASS_ID)).thenReturn(List.of(rule("SCORE_LOW")));
        when(recordMapper.scanLowScore(eq(CLASS_ID), any())).thenReturn(List.of(
                Map.of("studentUserId", STUDENT_ID, "avgScore", 35.0)));
        when(recordMapper.countRecentByRule(eq(CLASS_ID), eq("SCORE_LOW"), eq(STUDENT_ID), any()))
                .thenReturn(1);

        assertThat(service.scanClass(CLASS_ID, TEACHER_ID)).isZero();
        verify(recordMapper, never()).insertAiWarningRecord(any());
        verifyNoInteractions(notifyService);
    }

    @Test
    void scanClassIgnoresUnknownRuleType() {
        when(ruleMapper.selectEnabledByClassId(CLASS_ID)).thenReturn(List.of(rule("UNKNOWN")));

        assertThat(service.scanClass(CLASS_ID, TEACHER_ID)).isZero();
        verifyNoInteractions(recordMapper);
    }

    private AiWarningRule rule(String ruleType) {
        AiWarningRule rule = new AiWarningRule();
        rule.setRuleId(1L);
        rule.setClassId(CLASS_ID);
        rule.setTeacherUserId(TEACHER_ID);
        rule.setRuleType(ruleType);
        rule.setThreshold(60.0);
        rule.setConsecutiveTimes(2);
        rule.setEnabled("1");
        return rule;
    }

    private AiClass clazz(int status) {
        AiClass cls = new AiClass();
        cls.setClassId(CLASS_ID);
        cls.setClassName("一班");
        cls.setTeacherUserId(TEACHER_ID);
        cls.setStatus(status);
        return cls;
    }
}
