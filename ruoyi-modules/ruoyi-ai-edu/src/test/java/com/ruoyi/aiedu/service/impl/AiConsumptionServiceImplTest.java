package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DuplicateKeyException;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.AiConsumption;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiConsumptionMapper;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 课时消耗（扣课/退课）单元测试。
 *
 * <p>覆盖 P0-3 的两个修复：扣课前的归属与幂等校验、退款的操作者鉴权。
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AiConsumptionServiceImplTest {

    private static final Long STUDENT = 100L;
    private static final Long CLASS_ID = 200L;
    private static final Long SESSION = 300L;
    private static final Long TEACHER = 400L;
    private static final Long OTHER = 500L;
    private static final Long CONSUMPTION = 600L;

    @Mock
    private AiConsumptionMapper consumptionMapper;
    @Mock
    private AiClassMemberMapper classMemberMapper;
    @Mock
    private AiClassMapper classMapper;
    @Mock
    private AiClassSessionMapper classSessionMapper;

    @InjectMocks
    private AiConsumptionServiceImpl service;

    @BeforeEach
    void setUp() {
        AiClass clazz = new AiClass();
        clazz.setClassId(CLASS_ID);
        clazz.setTeacherUserId(TEACHER);
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz);

        AiClassMember member = new AiClassMember();
        member.setClassId(CLASS_ID);
        member.setStudentUserId(STUDENT);
        member.setStatus(1);
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT)).thenReturn(member);

        AiClassSessionVO session = new AiClassSessionVO();
        session.setSessionId(SESSION);
        session.setClassId(CLASS_ID);
        when(classSessionMapper.selectSessionById(SESSION)).thenReturn(session);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total_lessons", 10);
        stats.put("used_lessons", 2);
        stats.put("remain_lessons", 8);
        when(classMemberMapper.selectMemberStats(STUDENT, CLASS_ID)).thenReturn(stats);
        when(classMemberMapper.deductLessonAtomic(STUDENT, CLASS_ID)).thenReturn(1);
        when(classMemberMapper.refundLessonAtomic(STUDENT, CLASS_ID)).thenReturn(1);
    }

    @Test
    void deductStoresLessonOwnedBySameClass() {
        AiConsumption stored = new AiConsumption();
        stored.setConsumptionId(CONSUMPTION);
        when(consumptionMapper.insertConsumption(any())).thenReturn(1);
        // 未指定 session 归属时无需查课时

        service.deductLesson(STUDENT, CLASS_ID, null, "MANUAL");

        verifyInsertCalled();
        verifyAtomicDeductCalled();
    }

    @Test
    void deductRejectsSessionFromAnotherClass() {
        AiClassSessionVO alien = new AiClassSessionVO();
        alien.setSessionId(SESSION);
        alien.setClassId(999L);
        when(classSessionMapper.selectSessionById(SESSION)).thenReturn(alien);

        assertThatThrownBy(() -> service.deductLesson(STUDENT, CLASS_ID, SESSION, "MANUAL"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不属于该班级");

        // 幂等预检是一次查询，但绝不能产生插入或扣减
        org.mockito.Mockito.verify(consumptionMapper, never()).insertConsumption(any());
        org.mockito.Mockito.verify(classMemberMapper, never()).deductLessonAtomic(any(), any());
    }

    @Test
    void deductRejectsNonMember() {
        AiClassMember gone = new AiClassMember();
        gone.setClassId(CLASS_ID);
        gone.setStudentUserId(STUDENT);
        gone.setStatus(0);
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT)).thenReturn(gone);

        assertThatThrownBy(() -> service.deductLesson(STUDENT, CLASS_ID, null, "MANUAL"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不在此班级");

        org.mockito.Mockito.verify(consumptionMapper, never()).insertConsumption(any());
        org.mockito.Mockito.verify(classMemberMapper, never()).deductLessonAtomic(any(), any());
    }

    @Test
    void deductIsIdempotentWhenAlreadyConsumedForSession() {
        AiConsumption existing = new AiConsumption();
        existing.setConsumptionId(CONSUMPTION);
        when(consumptionMapper.selectByStudentAndSession(STUDENT, SESSION)).thenReturn(existing);

        int rows = service.deductLesson(STUDENT, CLASS_ID, SESSION, "ATTENDANCE");

        assertThat(rows).isEqualTo(1);
        org.mockito.Mockito.verify(consumptionMapper, never()).insertConsumption(any());
        org.mockito.Mockito.verify(classMemberMapper, never()).deductLessonAtomic(any(), any());
    }

    @Test
    void duplicateKeyIsTreatedAsIdempotentSuccess() {
        when(consumptionMapper.insertConsumption(any()))
                .thenThrow(new DuplicateKeyException("uk_student_session"));

        int rows = service.deductLesson(STUDENT, CLASS_ID, null, "MANUAL");

        assertThat(rows).isEqualTo(1);
    }

    @Test
    void refundAllowedForClassTeacher() {
        AiConsumption stored = storedConsumption();
        when(consumptionMapper.selectConsumptionById(CONSUMPTION)).thenReturn(stored);
        when(classMemberMapper.refundLessonAtomic(STUDENT, CLASS_ID)).thenReturn(1);

        int rows = service.refundLesson(CONSUMPTION, TEACHER, false);

        assertThat(rows).isEqualTo(1);
        org.mockito.Mockito.verify(consumptionMapper).deleteConsumptionById(CONSUMPTION);
    }

    @Test
    void refundAllowedForAdmin() {
        AiConsumption stored = storedConsumption();
        when(consumptionMapper.selectConsumptionById(CONSUMPTION)).thenReturn(stored);
        when(classMemberMapper.refundLessonAtomic(STUDENT, CLASS_ID)).thenReturn(1);

        service.refundLesson(CONSUMPTION, OTHER, true);

        org.mockito.Mockito.verify(consumptionMapper).deleteConsumptionById(CONSUMPTION);
    }

    @Test
    void refundRejectsNonTeacherNonAdmin() {
        AiConsumption stored = storedConsumption();
        when(consumptionMapper.selectConsumptionById(CONSUMPTION)).thenReturn(stored);

        assertThatThrownBy(() -> service.refundLesson(CONSUMPTION, OTHER, false))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权");

        org.mockito.Mockito.verify(consumptionMapper, never()).deleteConsumptionById(any());
        org.mockito.Mockito.verify(classMemberMapper, never()).refundLessonAtomic(any(), any());
    }

    private AiConsumption storedConsumption() {
        AiConsumption stored = new AiConsumption();
        stored.setConsumptionId(CONSUMPTION);
        stored.setStudentUserId(STUDENT);
        stored.setClassId(CLASS_ID);
        stored.setSessionId(SESSION);
        stored.setConsumedAt(new Date());
        return stored;
    }

    private void verifyInsertCalled() {
        org.mockito.Mockito.verify(consumptionMapper).insertConsumption(any());
    }

    private void verifyAtomicDeductCalled() {
        org.mockito.Mockito.verify(classMemberMapper).deductLessonAtomic(STUDENT, CLASS_ID);
    }
}
