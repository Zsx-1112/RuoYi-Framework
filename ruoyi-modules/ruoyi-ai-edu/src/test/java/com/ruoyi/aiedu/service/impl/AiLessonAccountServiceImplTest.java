package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiLessonAdjustLog;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiLessonAdjustLogMapper;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 课时账户调整的边界校验与审计流水。
 */
@ExtendWith(MockitoExtension.class)
class AiLessonAccountServiceImplTest {

    private static final Long CLASS_ID = 7L;
    private static final Long STUDENT_ID = 42L;
    private static final Long TEACHER_ID = 99L;

    @Mock
    private AiClassMemberMapper classMemberMapper;

    @Mock
    private AiClassMapper classMapper;

    @Mock
    private AiLessonAdjustLogMapper lessonLogMapper;

    @InjectMocks
    private AiLessonAccountServiceImpl service;

    @Test
    void rejectsZeroChange() {
        assertThatThrownBy(() -> service.adjustLesson(CLASS_ID, STUDENT_ID, 0, "", TEACHER_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不能为 0");
        verify(classMemberMapper, never()).adjustLessonAtomic(anyLong(), anyLong(), anyInt(), any());
    }

    @Test
    void rejectsOperatorWhoIsNotClassTeacher() {
        AiClass clazz = new AiClass();
        clazz.setClassId(CLASS_ID);
        clazz.setTeacherUserId(TEACHER_ID);
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz);

        assertThatThrownBy(() -> service.adjustLesson(CLASS_ID, STUDENT_ID, 10, "", 1234L))
                .isInstanceOf(ServiceException.class);
        verify(classMemberMapper, never()).adjustLessonAtomic(anyLong(), anyLong(), anyInt(), any());
    }

    @Test
    void rejectsStudentWhoIsNotActiveMember() {
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(classOf(TEACHER_ID));
        AiClassMember member = member(0, 0, 0, 0);
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID)).thenReturn(member);

        assertThatThrownBy(() -> service.adjustLesson(CLASS_ID, STUDENT_ID, 5, "", TEACHER_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("不在此班级中");
        verify(classMemberMapper, never()).adjustLessonAtomic(anyLong(), anyLong(), anyInt(), any());
    }

    @Test
    void rejectsDeductionThatWouldMakeRemainNegative() {
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(classOf(TEACHER_ID));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID))
                .thenReturn(member(1, 10, 3, 7));

        assertThatThrownBy(() -> service.adjustLesson(CLASS_ID, STUDENT_ID, -8, "", TEACHER_ID))
                .isInstanceOf(ServiceException.class);
        verify(classMemberMapper, never()).adjustLessonAtomic(anyLong(), anyLong(), anyInt(), any());
    }

    @Test
    void initializesLessonAccountAndWritesInitLog() {
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(classOf(TEACHER_ID));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID))
                .thenReturn(member(1, 0, 0, 0));
        when(classMemberMapper.adjustLessonAtomic(CLASS_ID, STUDENT_ID, 20, String.valueOf(TEACHER_ID)))
                .thenReturn(1);

        int rows = service.adjustLesson(CLASS_ID, STUDENT_ID, 20, " 首充 ", TEACHER_ID);

        assertThat(rows).isEqualTo(1);
        ArgumentCaptor<AiLessonAdjustLog> captor = ArgumentCaptor.forClass(AiLessonAdjustLog.class);
        verify(lessonLogMapper).insertLog(captor.capture());
        AiLessonAdjustLog log = captor.getValue();
        assertThat(log.getChangeType()).isEqualTo("INIT");
        assertThat(log.getChangeLessons()).isEqualTo(20);
        assertThat(log.getAfterTotal()).isEqualTo(20);
        assertThat(log.getAfterRemain()).isEqualTo(20);
        assertThat(log.getAfterUsed()).isZero();
        assertThat(log.getRemark()).isEqualTo("首充");
    }

    @Test
    void subsequentAdjustmentIsAuditedAsAdjust() {
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(classOf(TEACHER_ID));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID))
                .thenReturn(member(1, 20, 4, 16));
        when(classMemberMapper.adjustLessonAtomic(CLASS_ID, STUDENT_ID, -3, String.valueOf(TEACHER_ID)))
                .thenReturn(1);

        service.adjustLesson(CLASS_ID, STUDENT_ID, -3, null, TEACHER_ID);

        ArgumentCaptor<AiLessonAdjustLog> captor = ArgumentCaptor.forClass(AiLessonAdjustLog.class);
        verify(lessonLogMapper).insertLog(captor.capture());
        AiLessonAdjustLog log = captor.getValue();
        assertThat(log.getChangeType()).isEqualTo("ADJUST");
        assertThat(log.getBeforeRemain()).isEqualTo(16);
        assertThat(log.getAfterRemain()).isEqualTo(13);
        assertThat(log.getAfterTotal()).isEqualTo(17);
        assertThat(log.getRemark()).isEmpty();
    }

    @Test
    void failedAtomicUpdateDoesNotWriteLog() {
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(classOf(TEACHER_ID));
        when(classMemberMapper.selectByClassAndStudent(CLASS_ID, STUDENT_ID))
                .thenReturn(member(1, 10, 2, 8));
        when(classMemberMapper.adjustLessonAtomic(anyLong(), anyLong(), anyInt(), any())).thenReturn(0);

        assertThatThrownBy(() -> service.adjustLesson(CLASS_ID, STUDENT_ID, 5, "", TEACHER_ID))
                .isInstanceOf(ServiceException.class);
        verify(lessonLogMapper, never()).insertLog(any());
    }

    private AiClass classOf(Long teacherUserId) {
        AiClass clazz = new AiClass();
        clazz.setClassId(CLASS_ID);
        clazz.setTeacherUserId(teacherUserId);
        return clazz;
    }

    private AiClassMember member(int status, int total, int used, int remain) {
        AiClassMember member = new AiClassMember();
        member.setClassId(CLASS_ID);
        member.setStudentUserId(STUDENT_ID);
        member.setStatus(status);
        member.setTotalLessons(total);
        member.setUsedLessons(used);
        member.setRemainLessons(remain);
        return member;
    }
}
