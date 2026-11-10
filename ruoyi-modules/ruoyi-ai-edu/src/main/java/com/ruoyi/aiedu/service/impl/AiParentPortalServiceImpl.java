package com.ruoyi.aiedu.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiParentPortalMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.service.IAiAssignmentService;
import com.ruoyi.aiedu.service.IAiNotificationService;
import com.ruoyi.aiedu.service.IAiParentPortalService;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 家长端概览实现。
 *
 * <p>所有取数都先校验「家长—学生」已生效关系，未确认的申请看不到任何数据。</p>
 *
 * @author ruoyi
 */
@Service
public class AiParentPortalServiceImpl implements IAiParentPortalService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    /** 课表展望天数（含今天） */
    private static final int UPCOMING_DAYS = 7;
    /** 最近考勤条数 */
    private static final int RECENT_ATTENDANCE_LIMIT = 10;

    private final AiParentPortalMapper portalMapper;
    private final AiParentStudentMapper parentStudentMapper;
    private final AiClassMemberMapper classMemberMapper;
    private final IAiAssignmentService assignmentService;
    private final IAiNotificationService notificationService;

    public AiParentPortalServiceImpl(AiParentPortalMapper portalMapper,
                                     AiParentStudentMapper parentStudentMapper,
                                     AiClassMemberMapper classMemberMapper,
                                     IAiAssignmentService assignmentService,
                                     IAiNotificationService notificationService) {
        this.portalMapper = portalMapper;
        this.parentStudentMapper = parentStudentMapper;
        this.classMemberMapper = classMemberMapper;
        this.assignmentService = assignmentService;
        this.notificationService = notificationService;
    }

    @Override
    public Map<String, Object> identity(Long userId) {
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        List<AiClassMember> ownMemberships = classMemberMapper.selectActiveByStudentUserId(userId);
        boolean isStudent = ownMemberships != null && !ownMemberships.isEmpty();
        List<AiParentStudent> children = parentStudentMapper.selectActiveChildren(userId);
        List<AiParentStudent> pending = parentStudentMapper.selectPendingForStudent(userId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", userId);
        result.put("isStudent", isStudent);
        result.put("canApply", !isStudent);
        result.put("childCount", children == null ? 0 : children.size());
        result.put("pendingCount", pending == null ? 0 : pending.size());
        return result;
    }

    @Override
    public Map<String, Object> childOverview(Long parentUserId, Long studentUserId) {
        if (parentUserId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        if (studentUserId == null) {
            throw new ServiceException("请先选择孩子");
        }
        // 未生效的申请与不存在的学生返回同一错误，避免被用来探测账号
        AiParentStudent relation = parentStudentMapper.selectByParentAndStudent(parentUserId, studentUserId);
        if (relation == null && !UserConstants.isAdmin(parentUserId)) {
            throw new ServiceException(AiEduErrorCode.PARENT_NOT_FOUND.getMessage());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentUserId", studentUserId);
        result.put("relation", relation == null ? null : relation.getRelation());
        result.put("studentName", resolveStudentName(parentUserId, studentUserId));

        List<Map<String, Object>> lessons = portalMapper.selectChildLessons(studentUserId);
        result.put("lessons", lessons);
        Map<String, Object> lessonSummary = summarizeLessons(lessons);
        result.put("lessonSummary", lessonSummary);

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> sessions = portalMapper.selectSessionsBetween(studentUserId,
                today.format(DATE_FORMAT), today.plusDays(UPCOMING_DAYS - 1).format(DATE_FORMAT));
        result.put("todaySessions", filterByDate(sessions, today.format(DATE_FORMAT)));
        result.put("upcomingSessions", sessions);

        result.put("recentAttendance", portalMapper.selectRecentAttendance(studentUserId, RECENT_ATTENDANCE_LIMIT));
        result.put("attendanceSummary", summarizeAttendance(
                portalMapper.selectAttendanceSummary(studentUserId)));

        List<com.ruoyi.aiedu.domain.vo.AiAssignmentVO> pending =
                assignmentService.studentActiveAssignments(studentUserId);
        result.put("pendingAssignments", pending);
        result.put("pendingAssignmentCount", pending == null ? 0 : pending.size());

        result.put("unreadNotifications", notificationService.countMyUnread(parentUserId));
        return result;
    }

    private String resolveStudentName(Long parentUserId, Long studentUserId) {
        List<AiParentStudent> children = parentStudentMapper.selectActiveChildren(parentUserId);
        if (children == null) {
            return null;
        }
        for (AiParentStudent child : children) {
            if (studentUserId.equals(child.getStudentUserId())) {
                return child.getStudentName();
            }
        }
        return null;
    }

    private List<Map<String, Object>> filterByDate(List<Map<String, Object>> sessions, String date) {
        List<Map<String, Object>> today = new ArrayList<>();
        if (sessions == null) {
            return today;
        }
        for (Map<String, Object> session : sessions) {
            if (date.equals(String.valueOf(session.get("sessionDate")))) {
                today.add(session);
            }
        }
        return today;
    }

    private Map<String, Object> summarizeLessons(List<Map<String, Object>> lessons) {
        int total = 0;
        int used = 0;
        int remain = 0;
        if (lessons != null) {
            for (Map<String, Object> lesson : lessons) {
                total += toInt(lesson.get("totalLessons"));
                used += toInt(lesson.get("usedLessons"));
                remain += toInt(lesson.get("remainLessons"));
            }
        }
        Map<String, Object> summary = new LinkedHashMap<>(4);
        summary.put("totalLessons", total);
        summary.put("usedLessons", used);
        summary.put("remainLessons", remain);
        return summary;
    }

    private Map<String, Object> summarizeAttendance(List<Map<String, Object>> rows) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("PRESENT", 0);
        summary.put("ABSENT", 0);
        summary.put("LATE", 0);
        summary.put("LEAVE", 0);
        summary.put("EARLY", 0);
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String status = String.valueOf(row.get("status"));
                summary.put(status, toInt(row.get("cnt")));
            }
        }
        return summary;
    }

    private int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
