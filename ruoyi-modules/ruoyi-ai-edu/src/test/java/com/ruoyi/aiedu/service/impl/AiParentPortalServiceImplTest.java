package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.vo.AiAssignmentVO;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentPortalMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiAssignmentService;
import com.ruoyi.aiedu.service.IAiNotificationService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 家长端概览：只允许读取已确认关系下的孩子数据。
 */
@ExtendWith(MockitoExtension.class)
class AiParentPortalServiceImplTest {

    private static final Long PARENT_ID = 900L;
    private static final Long STUDENT_ID = 100L;

    @Mock
    private AiParentPortalMapper portalMapper;
    @Mock
    private AiParentStudentMapper parentStudentMapper;
    @Mock
    private AiClassMemberMapper classMemberMapper;
    @Mock
    private IAiAssignmentService assignmentService;
    @Mock
    private IAiNotificationService notificationService;

    @InjectMocks
    private AiParentPortalServiceImpl service;

    @Test
    void overviewRejectsUnboundParent() {
        when(parentStudentMapper.selectByParentAndStudent(PARENT_ID, STUDENT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.childOverview(PARENT_ID, STUDENT_ID))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("未关联");
        verify(portalMapper, never()).selectChildLessons(anyLong());
    }

    @Test
    void overviewRejectsNullStudent() {
        assertThatThrownBy(() -> service.childOverview(PARENT_ID, null))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("孩子");
    }

    @SuppressWarnings("unchecked")
    @Test
    void overviewAggregatesAllSections() {
        AiParentStudent relation = new AiParentStudent();
        relation.setParentUserId(PARENT_ID);
        relation.setStudentUserId(STUDENT_ID);
        relation.setRelation("母亲");
        when(parentStudentMapper.selectByParentAndStudent(PARENT_ID, STUDENT_ID)).thenReturn(relation);
        when(parentStudentMapper.selectActiveChildren(PARENT_ID)).thenReturn(List.of(childWithName()));
        when(portalMapper.selectChildLessons(STUDENT_ID)).thenReturn(List.of(
                Map.of("classId", 10L, "className", "初一(1)班", "totalLessons", 20, "usedLessons", 5, "remainLessons", 15)));
        when(portalMapper.selectSessionsBetween(anyLong(), anyString(), anyString())).thenReturn(List.of(
                Map.of("sessionId", 1L, "sessionDate", LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))));
        when(portalMapper.selectRecentAttendance(anyLong(), anyInt())).thenReturn(List.of(
                Map.of("attendanceId", 1L, "status", "PRESENT")));
        when(portalMapper.selectAttendanceSummary(STUDENT_ID)).thenReturn(List.of(
                Map.of("status", "PRESENT", "cnt", 8),
                Map.of("status", "ABSENT", "cnt", 2)));
        when(assignmentService.studentActiveAssignments(STUDENT_ID)).thenReturn(List.of(new AiAssignmentVO()));
        when(notificationService.countMyUnread(PARENT_ID)).thenReturn(3);

        Map<String, Object> overview = service.childOverview(PARENT_ID, STUDENT_ID);

        assertThat(overview).containsEntry("studentName", "小明").containsEntry("pendingAssignmentCount", 1)
                .containsEntry("unreadNotifications", 3);
        assertThat(overview.get("relation")).isEqualTo("母亲");
        assertThat((Map<String, Object>) overview.get("lessonSummary"))
                .containsEntry("totalLessons", 20).containsEntry("usedLessons", 5).containsEntry("remainLessons", 15);
        assertThat((Map<String, Object>) overview.get("attendanceSummary"))
                .containsEntry("PRESENT", 8).containsEntry("ABSENT", 2).containsEntry("LATE", 0);
        assertThat((List<?>) overview.get("todaySessions")).hasSize(1);
    }

    @Test
    void overviewAllowsAdminWithoutRelation() {
        // 管理员 user_id = 1 免关系校验
        when(parentStudentMapper.selectByParentAndStudent(1L, STUDENT_ID)).thenReturn(null);
        when(parentStudentMapper.selectActiveChildren(1L)).thenReturn(List.of());
        when(portalMapper.selectChildLessons(STUDENT_ID)).thenReturn(List.of());
        when(portalMapper.selectSessionsBetween(anyLong(), anyString(), anyString())).thenReturn(List.of());
        when(portalMapper.selectRecentAttendance(anyLong(), anyInt())).thenReturn(List.of());
        when(portalMapper.selectAttendanceSummary(STUDENT_ID)).thenReturn(List.of());
        when(assignmentService.studentActiveAssignments(STUDENT_ID)).thenReturn(List.of());
        when(notificationService.countMyUnread(1L)).thenReturn(0);

        Map<String, Object> overview = service.childOverview(1L, STUDENT_ID);

        assertThat(overview).containsEntry("studentUserId", STUDENT_ID);
    }

    @Test
    void identityMarksActiveStudent() {
        when(classMemberMapper.selectActiveByStudentUserId(STUDENT_ID)).thenReturn(List.of(new AiClassMember()));
        when(parentStudentMapper.selectActiveChildren(STUDENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectPendingForStudent(STUDENT_ID)).thenReturn(List.of());

        Map<String, Object> identity = service.identity(STUDENT_ID);

        assertThat(identity).containsEntry("isStudent", true).containsEntry("canApply", false);
    }

    @Test
    void identityAllowsParentApply() {
        when(classMemberMapper.selectActiveByStudentUserId(PARENT_ID)).thenReturn(List.of());
        when(parentStudentMapper.selectActiveChildren(PARENT_ID)).thenReturn(List.of(childWithName()));
        when(parentStudentMapper.selectPendingForStudent(PARENT_ID)).thenReturn(List.of(new AiParentStudent()));

        Map<String, Object> identity = service.identity(PARENT_ID);

        assertThat(identity).containsEntry("isStudent", false).containsEntry("canApply", true)
                .containsEntry("childCount", 1).containsEntry("pendingCount", 1);
    }

    private AiParentStudent childWithName() {
        AiParentStudent child = new AiParentStudent();
        child.setStudentUserId(STUDENT_ID);
        child.setStudentName("小明");
        return child;
    }
}
