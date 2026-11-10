package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.ParentBindStatus;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 家长端闭环：申请 → 确认/拒绝 的状态机与越权校验。
 */
@ExtendWith(MockitoExtension.class)
class AiParentStudentServiceImplTest {

    private static final Long PARENT_ID = 900L;
    private static final Long STUDENT_ID = 100L;
    private static final Long TEACHER_ID = 200L;
    private static final Long CLASS_ID = 10L;

    @Mock
    private AiParentStudentMapper parentStudentMapper;
    @Mock
    private AiClassMapper classMapper;
    @Mock
    private AiClassMemberMapper classMemberMapper;

    @InjectMocks
    private AiParentStudentServiceImpl service;

    @Test
    void applyRejectsApplicantWhoIsActiveStudent() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of(member(STUDENT_ID)));

        assertThatThrownBy(() -> service.apply(PARENT_ID, "13800000000", "父亲"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("学生账号");
        verify(parentStudentMapper, never()).insertParentStudent(any());
    }

    @Test
    void applyRejectsUnknownPhone() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(null);

        assertThatThrownBy(() -> service.apply(PARENT_ID, "13800000000", "父亲"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("未找到该学生");
    }

    @Test
    void applyRejectsSelfBinding() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(PARENT_ID);

        assertThatThrownBy(() -> service.apply(PARENT_ID, "13800000000", "父亲"))
                .isInstanceOf(ServiceException.class);
    }

    @Test
    void applyRejectsStudentWithoutClass() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(STUDENT_ID);
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of());

        assertThatThrownBy(() -> service.apply(PARENT_ID, "13800000000", "父亲"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("尚未加入任何班级");
    }

    @Test
    void applyCreatesPendingRelation() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(STUDENT_ID);
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(parentStudentMapper.selectAnyByParentAndStudent(PARENT_ID, STUDENT_ID)).thenReturn(null);
        when(parentStudentMapper.insertParentStudent(any())).thenReturn(1);

        assertThat(service.apply(PARENT_ID, "13800000000", "母亲")).isEqualTo(1);
        assertThat(capturedInsert().getStatus()).isEqualTo(ParentBindStatus.PENDING.getCode());
        assertThat(capturedInsert().getRelation()).isEqualTo("母亲");
    }

    @Test
    void applyRejectsDuplicatePending() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(STUDENT_ID);
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(parentStudentMapper.selectAnyByParentAndStudent(PARENT_ID, STUDENT_ID))
                .thenReturn(relation(ParentBindStatus.PENDING.getCode()));

        assertThatThrownBy(() -> service.apply(PARENT_ID, "13800000000", "父亲"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("等待");
    }

    @Test
    void applyRejectsAlreadyActive() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(STUDENT_ID);
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(parentStudentMapper.selectAnyByParentAndStudent(PARENT_ID, STUDENT_ID))
                .thenReturn(relation(ParentBindStatus.ACTIVE.getCode()));

        assertThatThrownBy(() -> service.apply(PARENT_ID, "13800000000", "父亲"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已存在");
    }

    @Test
    void applyResetsRejectedRelation() {
        AiParentStudent rejected = relation(ParentBindStatus.REJECTED.getCode());
        rejected.setId(77L);
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectUserIdByPhone("13800000000")).thenReturn(STUDENT_ID);
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(parentStudentMapper.selectAnyByParentAndStudent(PARENT_ID, STUDENT_ID)).thenReturn(rejected);
        when(parentStudentMapper.updateStatus(eq(77L), eq(ParentBindStatus.PENDING.getCode()), eq(PARENT_ID),
                any(), any(), any())).thenReturn(1);

        assertThat(service.apply(PARENT_ID, "13800000000", "父亲")).isEqualTo(1);
        verify(parentStudentMapper, never()).insertParentStudent(any());
    }

    @Test
    void confirmRejectsProcessedRelation() {
        when(parentStudentMapper.selectById(5L)).thenReturn(relation(ParentBindStatus.ACTIVE.getCode()));

        assertThatThrownBy(() -> service.confirm(STUDENT_ID, "student", 5L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已处理");
        verify(parentStudentMapper, never()).updateStatus(anyLong(), any(), any(), any(), any(), any());
    }

    @Test
    void confirmRejectsOutsider() {
        when(parentStudentMapper.selectById(5L)).thenReturn(relation(ParentBindStatus.PENDING.getCode()));
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz(999L));

        assertThatThrownBy(() -> service.confirm(555L, "outsider", 5L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无权");
    }

    @Test
    void studentCanConfirmOwnApplication() {
        when(parentStudentMapper.selectById(5L)).thenReturn(relation(ParentBindStatus.PENDING.getCode()));
        when(parentStudentMapper.updateStatus(eq(5L), eq(ParentBindStatus.ACTIVE.getCode()), eq(PARENT_ID),
                eq("student"), any(), eq("student"))).thenReturn(1);

        assertThat(service.confirm(STUDENT_ID, "student", 5L)).isEqualTo(1);
    }

    @Test
    void teacherCanConfirmClassApplication() {
        when(parentStudentMapper.selectById(5L)).thenReturn(relation(ParentBindStatus.PENDING.getCode()));
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz(TEACHER_ID));
        when(parentStudentMapper.updateStatus(eq(5L), eq(ParentBindStatus.ACTIVE.getCode()), eq(PARENT_ID),
                eq("teacher"), any(), eq("teacher"))).thenReturn(1);

        assertThat(service.confirm(TEACHER_ID, "teacher", 5L)).isEqualTo(1);
    }

    @Test
    void rejectMarksRelationRejected() {
        when(parentStudentMapper.selectById(5L)).thenReturn(relation(ParentBindStatus.PENDING.getCode()));
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(member(STUDENT_ID)));
        when(classMapper.selectByClassId(CLASS_ID)).thenReturn(clazz(TEACHER_ID));
        when(parentStudentMapper.updateStatus(eq(5L), eq(ParentBindStatus.REJECTED.getCode()), eq(PARENT_ID),
                eq("teacher"), any(), eq("teacher"))).thenReturn(1);

        assertThat(service.reject(TEACHER_ID, "teacher", 5L)).isEqualTo(1);
    }

    private AiParentStudent capturedInsert() {
        ArgumentCaptor<AiParentStudent> captor = ArgumentCaptor.forClass(AiParentStudent.class);
        verify(parentStudentMapper).insertParentStudent(captor.capture());
        return captor.getValue();
    }

    private AiParentStudent relation(int status) {
        AiParentStudent relation = new AiParentStudent();
        relation.setId(5L);
        relation.setParentUserId(PARENT_ID);
        relation.setStudentUserId(STUDENT_ID);
        relation.setApplyUserId(PARENT_ID);
        relation.setStatus(status);
        return relation;
    }

    private AiClassMember member(Long studentUserId) {
        AiClassMember member = new AiClassMember();
        member.setClassId(CLASS_ID);
        member.setStudentUserId(studentUserId);
        member.setStatus(1);
        return member;
    }

    private AiClass clazz(Long teacherUserId) {
        AiClass clazz = new AiClass();
        clazz.setClassId(CLASS_ID);
        clazz.setTeacherUserId(teacherUserId);
        return clazz;
    }
}
