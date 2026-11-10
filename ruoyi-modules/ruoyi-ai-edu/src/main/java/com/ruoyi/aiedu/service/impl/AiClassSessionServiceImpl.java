package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiAttendance;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.AiParentStudent;
import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.AttendanceStatus;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.mapper.AiAttendanceMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiParentStudentMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.aiedu.service.IAiClassSessionService;
import com.ruoyi.aiedu.service.IAiConsumptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AiClassSessionServiceImpl implements IAiClassSessionService {

    private static final Logger log = LoggerFactory.getLogger(AiClassSessionServiceImpl.class);

    private static final String SESSION_STATUS_SCHEDULED = "SCHEDULED";
    private static final String SESSION_STATUS_ONGOING = "ONGOING";
    private static final String SESSION_STATUS_COMPLETED = "COMPLETED";
    private static final String SESSION_STATUS_CANCELLED = "CANCELLED";

    private final AiClassSessionMapper sessionMapper;
    private final AiScheduleMapper scheduleMapper;
    private final AiAttendanceMapper attendanceMapper;
    private final AiClassMemberMapper classMemberMapper;
    private final AiParentStudentMapper parentStudentMapper;
    private final IAiConsumptionService consumptionService;

    /** 滚动生成未来多少天的课时 */
    @Value("${aiedu.schedule.generate-days:14}")
    private int generateDays = 14;

    public AiClassSessionServiceImpl(AiClassSessionMapper sessionMapper, AiScheduleMapper scheduleMapper,
                                     AiAttendanceMapper attendanceMapper, AiClassMemberMapper classMemberMapper,
                                     AiParentStudentMapper parentStudentMapper,
                                     IAiConsumptionService consumptionService) {
        this.sessionMapper = sessionMapper;
        this.scheduleMapper = scheduleMapper;
        this.attendanceMapper = attendanceMapper;
        this.classMemberMapper = classMemberMapper;
        this.parentStudentMapper = parentStudentMapper;
        this.consumptionService = consumptionService;
    }

    /**
     * 根据 ID 查询课时详情（教师/管理员）。
     *
     * @param sessionId 课时ID
     * @return 课时视图对象
     * @throws ServiceException 课时不存在
     */
    @Override
    public AiClassSessionVO selectSessionById(Long sessionId) {
        AiClassSessionVO vo = sessionMapper.selectSessionById(sessionId);
        requireSessionOwner(requireCurrentUserId(), vo);
        return vo;
    }

    /**
     * 条件查询课时列表（教师端）。
     *
     * @param session 查询条件
     * @return 课时视图对象列表
     */
    @Override
    public List<AiClassSessionVO> selectSessionList(AiClassSession session) {
        Long currentUserId = requireCurrentUserId();
        if (!isAdmin(currentUserId)) {
            session.setTeacherUserId(currentUserId);
        }
        return sessionMapper.selectSessionList(session);
    }

    /**
     * 查询教师今日的课时列表。
     *
     * @param teacherUserId 教师用户ID
     * @return 今日课时视图对象列表
     */
    @Override
    public List<AiClassSessionVO> selectTodaySessions(Long teacherUserId) {
        Long currentUserId = requireCurrentUserId();
        if (!isAdmin(currentUserId) && !currentUserId.equals(teacherUserId)) {
            throw new ServiceException(AiEduErrorCode.SESSION_NOT_FOUND.getMessage());
        }
        return sessionMapper.selectTodaySessions(teacherUserId);
    }

    /**
     * 学生/家长课表：按本人（或子女）所在班级过滤。
     *
     * @param userId  当前用户ID
     * @param classId 班级ID（可选）
     * @param date    日期（可选）
     * @return 课时列表
     */
    @Override
    public List<AiClassSessionVO> selectStudentSessionList(Long userId, Long classId, Date date) {
        List<Long> classIds = resolveAccessibleClassIds(userId, classId);
        if (classIds.isEmpty()) {
            return Collections.emptyList();
        }
        AiClassSession query = new AiClassSession();
        query.setClassIds(classIds);
        query.setSessionDate(date);
        return sessionMapper.selectSessionList(query);
    }

    /**
     * 学生/家长查看单节课时详情，校验其确实在可访问班级中。
     */
    @Override
    public AiClassSessionVO selectStudentSessionById(Long sessionId, Long userId) {
        AiClassSessionVO vo = sessionMapper.selectSessionById(sessionId);
        if (vo == null) {
            throw new ServiceException(AiEduErrorCode.SESSION_NOT_FOUND.getMessage());
        }
        resolveAccessibleClassIds(userId, vo.getClassId());
        return vo;
    }

    /**
     * 开始上课，将课时状态由 SCHEDULED 变更为 ONGOING。
     *
     * @param sessionId 课时ID
     * @param topic     本节课主题
     * @return 更新后的课时视图对象
     * @throws ServiceException 课时不存在或已开始
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiClassSessionVO startSession(Long sessionId, String topic) {
        AiClassSessionVO session = selectSessionById(sessionId);
        if (!SESSION_STATUS_SCHEDULED.equals(session.getStatus())) {
            throw new ServiceException(AiEduErrorCode.SESSION_ALREADY_STARTED.getMessage());
        }
        AiClassSession update = new AiClassSession();
        update.setSessionId(sessionId);
        update.setTopic(topic);
        update.setStatus(SESSION_STATUS_ONGOING);
        update.setActualStart(new Date());
        sessionMapper.updateSession(update);
        return sessionMapper.selectSessionById(sessionId);
    }

    /**
     * 结束上课，将课时状态由 ONGOING 变更为 COMPLETED，并为未签到学生生成缺勤记录。
     *
     * @param sessionId 课时ID
     * @return 更新后的课时视图对象
     * @throws ServiceException 课时不存在或已结束
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiClassSessionVO endSession(Long sessionId) {
        AiClassSessionVO session = selectSessionById(sessionId);
        if (!SESSION_STATUS_ONGOING.equals(session.getStatus())) {
            throw new ServiceException(AiEduErrorCode.SESSION_ALREADY_ENDED.getMessage());
        }
        AiClassSession update = new AiClassSession();
        update.setSessionId(sessionId);
        update.setStatus(SESSION_STATUS_COMPLETED);
        update.setActualEnd(new Date());
        sessionMapper.updateSession(update);
        settleAbsentStudents(sessionId, session.getClassId());
        return sessionMapper.selectSessionById(sessionId);
    }

    /**
     * 取消课时：退还未消费课时并清理考勤（已完成课时不可取消）。
     *
     * @param sessionId 课时ID
     * @return 影响行数
     * @throws ServiceException 课时不存在或已完成
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelSession(Long sessionId) {
        AiClassSessionVO session = selectSessionById(sessionId);
        if (SESSION_STATUS_COMPLETED.equals(session.getStatus())) {
            throw new ServiceException(AiEduErrorCode.SESSION_ALREADY_ENDED.getMessage());
        }
        AiClassSession update = new AiClassSession();
        update.setSessionId(sessionId);
        update.setStatus(SESSION_STATUS_CANCELLED);
        int rows = sessionMapper.updateSession(update);
        // 取消课时后账实一致：退回已扣课时、删除考勤记录
        consumptionService.refundSessionConsumption(sessionId);
        attendanceMapper.deleteBySessionId(sessionId);
        return rows;
    }

    /**
     * 根据排课计划生成未来 N 天的课时记录（跳过已存在的课时）。
     *
     * @param scheduleId 排课计划ID
     * @return 新增课时数
     * @throws ServiceException 排课计划不存在
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateSessionsFromSchedule(Long scheduleId) {
        Long currentUserId = requireCurrentUserId();
        AiSchedule fullSchedule = scheduleMapper.selectScheduleById(scheduleId);
        if (fullSchedule == null || !isAdmin(currentUserId) && !currentUserId.equals(fullSchedule.getTeacherUserId())) {
            throw new ServiceException(AiEduErrorCode.SCHEDULE_NOT_FOUND.getMessage());
        }
        LocalDate start = LocalDate.now();
        return generateForSchedule(fullSchedule, start, start.plusDays(generateDays));
    }

    /**
     * 每日滚动生成所有启用排课的课时（定时任务调用，无登录用户）。
     *
     * @return 新增课时总数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateRollingSessions() {
        return generateRollingSessions(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateRollingSessions(Long operatorUserId) {
        List<com.ruoyi.aiedu.domain.vo.AiScheduleVO> schedules = scheduleMapper.selectAllActive();
        if (schedules == null || schedules.isEmpty()) {
            return 0;
        }
        boolean generateAll = operatorUserId == null || isAdmin(operatorUserId);
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(Math.max(generateDays, 1));
        int total = 0;
        for (AiSchedule schedule : schedules) {
            // 权限收敛：教师只生成自己所带班级的课时
            if (!generateAll && !operatorUserId.equals(schedule.getTeacherUserId())) {
                continue;
            }
            try {
                total += generateForSchedule(schedule, start, end);
            } catch (Exception e) {
                // 单个排课失败不影响其他排课
                log.error("滚动生成课时失败 scheduleId={} classId={}: {}",
                        schedule.getScheduleId(), schedule.getClassId(), e.getMessage(), e);
            }
        }
        return total;
    }

    /**
     * 为单个排课在指定日期区间内生成课时。
     */
    private int generateForSchedule(AiSchedule schedule, LocalDate start, LocalDate end) {
        if (schedule == null || schedule.getWeekday() == null || schedule.getClassId() == null) {
            return 0;
        }
        Set<LocalDate> existing = sessionMapper.selectSessionsBySchedule(schedule.getScheduleId()).stream()
                .map(s -> toLocalDate(s.getSessionDate()))
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        List<AiClassSession> sessions = new ArrayList<>();
        LocalDate current = start;
        while (!current.isAfter(end)) {
            if (current.getDayOfWeek().getValue() == schedule.getWeekday() && !existing.contains(current)) {
                AiClassSession session = new AiClassSession();
                session.setScheduleId(schedule.getScheduleId());
                session.setClassId(schedule.getClassId());
                session.setTeacherUserId(schedule.getTeacherUserId());
                session.setSessionDate(java.sql.Date.valueOf(current));
                session.setStartTime(schedule.getStartTime());
                session.setEndTime(schedule.getEndTime());
                session.setLocation(schedule.getLocation());
                session.setTopic("");
                session.setStatus(SESSION_STATUS_SCHEDULED);
                session.setCreateBy("system");
                session.setCreateTime(new Date());
                session.setUpdateBy("system");
                session.setUpdateTime(new Date());
                sessions.add(session);
            }
            current = current.plusDays(1);
        }
        if (sessions.isEmpty()) {
            return 0;
        }
        return sessionMapper.batchInsertSessions(sessions);
    }

    /**
     * 结束课时后，为未签到的在班学生生成缺勤记录。
     */
    private void settleAbsentStudents(Long sessionId, Long classId) {
        List<AiClassMember> members = classMemberMapper.selectActiveByClassId(classId);
        if (members == null || members.isEmpty()) {
            return;
        }
        List<Long> studentIds = members.stream()
                .map(AiClassMember::getStudentUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (studentIds.isEmpty()) {
            return;
        }
        Set<Long> attended = attendanceMapper.selectBySessionAndStudents(sessionId, studentIds).stream()
                .map(AiAttendance::getStudentUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        Date now = new Date();
        List<AiAttendance> absentRows = new ArrayList<>();
        for (Long studentId : studentIds) {
            if (attended.contains(studentId)) {
                continue;
            }
            AiAttendance row = new AiAttendance();
            row.setSessionId(sessionId);
            row.setClassId(classId);
            row.setStudentUserId(studentId);
            row.setStatus(AttendanceStatus.ABSENT);
            row.setSource("AUTO");
            row.setRemark("下课自动结算");
            row.setCreateTime(now);
            absentRows.add(row);
        }
        if (!absentRows.isEmpty()) {
            attendanceMapper.insertAttendanceBatch(absentRows);
        }
    }

    /**
     * 解析当前用户可访问的班级：学生取在班班级，家长取子女在班班级。
     */
    private List<Long> resolveAccessibleClassIds(Long userId, Long classId) {
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        if (isAdmin(userId)) {
            return classId == null ? Collections.emptyList() : List.of(classId);
        }
        LinkedHashSet<Long> classIds = new LinkedHashSet<>();
        for (AiClassMember membership : classMemberMapper.selectActiveByStudentUserId(userId)) {
            if (membership.getClassId() != null) {
                classIds.add(membership.getClassId());
            }
        }
        for (AiParentStudent relation : parentStudentMapper.selectByParent(userId)) {
            for (AiClassMember membership : classMemberMapper.selectActiveByStudentUserId(relation.getStudentUserId())) {
                if (membership.getClassId() != null) {
                    classIds.add(membership.getClassId());
                }
            }
        }
        if (classId != null) {
            if (!classIds.contains(classId)) {
                throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
            }
            return List.of(classId);
        }
        return new ArrayList<>(classIds);
    }

    private LocalDate toLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        if (date instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new ServiceException(AiEduErrorCode.UNAUTHORIZED.getMessage());
        }
        return userId;
    }

    private boolean isAdmin(Long userId) {
        return UserConstants.isAdmin(userId);
    }

    private void requireSessionOwner(Long currentUserId, AiClassSession session) {
        if (session == null || !isAdmin(currentUserId) && !currentUserId.equals(session.getTeacherUserId())) {
            throw new ServiceException(AiEduErrorCode.SESSION_NOT_FOUND.getMessage());
        }
    }
}
