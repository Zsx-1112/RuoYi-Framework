package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiAttendance;
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiClassMember;
import com.ruoyi.aiedu.domain.AttendanceStatus;
import com.ruoyi.aiedu.domain.dto.AiAttendanceManualDTO;
import com.ruoyi.aiedu.domain.vo.AiAttendanceVO;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.domain.vo.AiSessionAttendanceVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.aiedu.mapper.AiAttendanceMapper;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiClassMemberMapper;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.service.IAiAttendanceService;
import com.ruoyi.aiedu.service.IAiConsumptionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AiAttendanceServiceImpl implements IAiAttendanceService {

    private static final int MEMBER_STATUS_ACTIVE = 1;

    /** 课时状态：已取消 */
    private static final String SESSION_STATUS_CANCELLED = "CANCELLED";

    /** 签到提前量：开课前 30 分钟起可签到 */
    private static final long CHECKIN_EARLY_MILLIS = 30L * 60L * 1000L;

    /** 超过开课时间多少分钟记为迟到 */
    @Value("${aiedu.attendance.late-minutes:10}")
    private int lateMinutes = 10;

    private final AiAttendanceMapper attendanceMapper;
    private final AiClassSessionMapper sessionMapper;
    private final AiClassMapper classMapper;
    private final AiClassMemberMapper classMemberMapper;
    private final IAiConsumptionService consumptionService;

    public AiAttendanceServiceImpl(AiAttendanceMapper attendanceMapper, AiClassSessionMapper sessionMapper,
                                   AiClassMapper classMapper, AiClassMemberMapper classMemberMapper,
                                   IAiConsumptionService consumptionService) {
        this.attendanceMapper = attendanceMapper;
        this.sessionMapper = sessionMapper;
        this.classMapper = classMapper;
        this.classMemberMapper = classMemberMapper;
        this.consumptionService = consumptionService;
    }

    /**
     * 根据会话ID查询会话出勤情况
     * 查询指定会话的出勤记录，并统计各种出勤状态的数量（出席、缺席、迟到、请假、早退）
     *
     * @param sessionId 会话ID
     * @return 会话出勤视图对象，包含会话ID、出勤记录列表及各状态统计数量
     */
    @Override
    public AiSessionAttendanceVO selectSessionAttendance(Long sessionId, Long operatorUserId) {
        // 查询会话信息
        var session = sessionMapper.selectSessionById(sessionId);
        if (session == null) {
            // 会话不存在时抛出异常
            throw new ServiceException(AiEduErrorCode.SESSION_NOT_FOUND.getMessage());
        }
        // 归属校验：仅班级教师或班级成员可查看
        if (!isClassTeacher(operatorUserId, session.getClassId())
                && !isActiveMember(operatorUserId, session.getClassId())) {
            throw new ServiceException(AiEduErrorCode.ATTENDANCE_ACCESS_DENIED.getMessage());
        }
        // 查询会话下的所有出勤记录
        List<AiAttendanceVO> records = attendanceMapper.selectAttendanceBySession(sessionId);
        // 非教师/管理员只返回本人记录，避免学生/家长看到同班其他学生的考勤
        if (!UserConstants.isAdmin(operatorUserId) && !isClassTeacher(operatorUserId, session.getClassId())) {
            records = records.stream()
                    .filter(r -> operatorUserId != null && operatorUserId.equals(r.getStudentUserId()))
                    .collect(java.util.stream.Collectors.toList());
        }
        // 创建会话出勤视图对象
        AiSessionAttendanceVO vo = new AiSessionAttendanceVO();
        vo.setSessionId(sessionId);
        vo.setRecords(records);
        // 统计各种出勤状态的数量
        vo.setPresentCount((int) records.stream().filter(r -> AttendanceStatus.PRESENT == r.getStatus()).count());
        vo.setAbsentCount((int) records.stream().filter(r -> AttendanceStatus.ABSENT == r.getStatus()).count());
        vo.setLateCount((int) records.stream().filter(r -> AttendanceStatus.LATE == r.getStatus()).count());
        vo.setLeaveCount((int) records.stream().filter(r -> AttendanceStatus.LEAVE == r.getStatus()).count());
        vo.setEarlyCount((int) records.stream().filter(r -> AttendanceStatus.EARLY == r.getStatus()).count());
        return vo;
    }

    /**
     * 查询出勤记录列表
     * 根据传入的出勤条件查询出勤记录列表
     *
     * @param attendance 出勤查询条件
     * @return 出勤记录视图对象列表
     */
    @Override
    public List<AiAttendanceVO> selectAttendanceList(AiAttendance attendance) {
        return attendanceMapper.selectAttendanceList(attendance);
    }

    /**
     * 学生签到方法
     * 为指定会话和学生的组合创建签到记录
     *
     * @param sessionId     会话ID，标识特定的教学会话
     * @param studentUserId 学生用户ID，标识进行签到的学生
     * @param source        签到来源，用于记录签到行为的触发渠道
     * @return 返回创建的签到记录视图对象
     * @throws ServiceException 当学生已在该会话中签到或会话不存在时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiAttendanceVO checkin(Long sessionId, Long studentUserId, String source, Long operatorUserId) {
        // 检查该学生是否已在该会话中签到过
        AiAttendance existing = attendanceMapper.selectBySessionAndStudent(sessionId, studentUserId);
        if (existing != null) {
            // 如果已存在签到记录则抛出异常
            throw new ServiceException(AiEduErrorCode.ATTENDANCE_ALREADY_EXISTS.getMessage());
        }
        var session = sessionMapper.selectSessionById(sessionId);
        if (session == null) {
            // 会话不存在时抛出异常
            throw new ServiceException(AiEduErrorCode.SESSION_NOT_FOUND.getMessage());
        }
        // 状态与时间窗校验：取消的课时不可签到（否则白白扣课时），未来/已结束的课时不可补签
        validateSessionForCheckin(session);
        // 归属校验：本人签到需为班级在班成员；代他人签到需为班级教师
        if (studentUserId.equals(operatorUserId)) {
            if (!isActiveMember(studentUserId, session.getClassId())) {
                throw new ServiceException(AiEduErrorCode.ATTENDANCE_ACCESS_DENIED.getMessage());
            }
        } else if (!isClassTeacher(operatorUserId, session.getClassId())) {
            throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
        }
        // 创建新的出勤记录：按签到时间推导出勤/迟到
        Date now = new Date();
        AiAttendance attendance = new AiAttendance();
        attendance.setSessionId(sessionId);
        attendance.setClassId(session.getClassId());
        attendance.setStudentUserId(studentUserId);
        attendance.setStatus(resolveCheckinStatus(session, now));
        attendance.setCheckinTime(now);
        attendance.setSource(source);
        attendanceMapper.insertAttendance(attendance);
        return attendanceMapper.selectAttendanceById(attendance.getAttendanceId());
    }

    /**
     * 带课时扣除的学生签到方法
     * 为指定会话和学生的组合创建签到记录，并同时扣除相应的课时消费
     *
     * @param sessionId     会话ID，标识特定的教学会话
     * @param studentUserId 学生用户ID，标识进行签到的学生
     * @param source        签到来源，用于记录签到行为的触发渠道
     * @return 返回创建的签到记录视图对象
     * @throws ServiceException 当学生已在该会话中签到或会话不存在时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiAttendanceVO checkinWithDeduct(Long sessionId, Long studentUserId, String source, Long operatorUserId) {
        // 先执行签到操作
        AiAttendanceVO record = checkin(sessionId, studentUserId, source, operatorUserId);
        // 仅出勤/迟到扣课；缺勤/请假/早退不扣
        if (isConsumingStatus(record.getStatus())) {
            consumptionService.deductLesson(studentUserId, record.getClassId(), sessionId, source);
        }
        return record;
    }

    /**
     * 批量手动出勤记录方法
     * 为指定会话和班级批量设置学生的出勤状态，支持更新现有记录或插入新记录
     *
     * @param sessionId 会话ID，标识特定的教学会话
     * @param classId   班级ID，标识学生所属的班级
     * @param items     手动出勤项目列表，包含每个学生的出勤状态和备注信息
     * @return 返回成功处理的出勤记录数量
     * @throws ServiceException 当指定会话不存在时抛出异常
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchManualAttendance(Long sessionId, Long classId, List<AiAttendanceManualDTO.StudentAttendanceItem> items, Long operatorUserId) {
        var session = sessionMapper.selectSessionById(sessionId);
        if (session == null) {
            throw new ServiceException(AiEduErrorCode.SESSION_NOT_FOUND.getMessage());
        }
        // 会话与班级必须一致，防止把考勤写到无关班级
        if (!session.getClassId().equals(classId)) {
            throw new ServiceException(AiEduErrorCode.SESSION_CLASS_MISMATCH.getMessage());
        }
        // 已取消的课时不接受任何考勤（含人工补录）
        if (SESSION_STATUS_CANCELLED.equals(session.getStatus())) {
            throw new ServiceException("该课时已取消，无法记录考勤");
        }
        // 归属校验：仅班级教师可批量维护考勤
        if (!isClassTeacher(operatorUserId, classId)) {
            throw new ServiceException(AiEduErrorCode.CLASS_ACCESS_DENIED.getMessage());
        }
        // 逐条校验学生确为该班成员，防止把考勤写到任意用户ID
        Set<Long> memberIds = new LinkedHashSet<>();
        for (AiClassMember member : classMemberMapper.selectByClassId(classId)) {
            if (member.getStudentUserId() != null) {
                memberIds.add(member.getStudentUserId());
            }
        }
        for (var item : items) {
            if (item.getStudentUserId() == null || !memberIds.contains(item.getStudentUserId())) {
                throw new ServiceException("学生不在此班级中，无法记录考勤");
            }
        }
        // 一次查回该批次涉及学生的已有出勤记录，避免逐学生查询
        Map<Long, AiAttendance> existingByStudent = new HashMap<>();
        LinkedHashSet<Long> studentIdSet = new LinkedHashSet<>();
        for (var item : items) {
            if (item.getStudentUserId() != null) {
                studentIdSet.add(item.getStudentUserId());
            }
        }
        if (!studentIdSet.isEmpty()) {
            for (AiAttendance row : attendanceMapper.selectBySessionAndStudents(sessionId, new ArrayList<>(studentIdSet))) {
                existingByStudent.put(row.getStudentUserId(), row);
            }
        }
        // 先收集，再一次多值 INSERT；已存在的记录走 UPDATE
        List<AiAttendance> toInsert = new ArrayList<>();
        List<AiAttendance> toUpdate = new ArrayList<>();
        int count = 0;
        for (var item : items) {
            AiAttendance existing = existingByStudent.get(item.getStudentUserId());
            if (existing != null) {
                existing.setStatus(item.getStatus());
                existing.setRemark(item.getRemark());
                existing.setSource("MANUAL");
                // 尚未落库的记录（同批次内重复学生）在对象上直接改写即可，无需 update
                if (existing.getAttendanceId() != null) {
                    toUpdate.add(existing);
                }
            } else {
                AiAttendance attendance = new AiAttendance();
                attendance.setSessionId(sessionId);
                attendance.setClassId(classId);
                attendance.setStudentUserId(item.getStudentUserId());
                attendance.setStatus(item.getStatus());
                attendance.setSource("MANUAL");
                attendance.setRemark(item.getRemark());
                toInsert.add(attendance);
                // 与逐条"先插后查"的顺序语义保持一致：同批次重复学生按已存在处理
                existingByStudent.put(item.getStudentUserId(), attendance);
            }
            count++;
        }
        if (!toInsert.isEmpty()) {
            attendanceMapper.insertAttendanceBatch(toInsert);
        }
        for (AiAttendance row : toUpdate) {
            attendanceMapper.updateAttendance(row);
        }
        // 考勤与消课保持一致：出勤/迟到扣课，缺勤/请假/早退退课
        for (var item : items) {
            boolean shouldConsume = isConsumingStatus(item.getStatus());
            try {
                consumptionService.syncLessonConsumption(item.getStudentUserId(), classId, sessionId,
                        shouldConsume, "MANUAL");
            } catch (ServiceException e) {
                throw new ServiceException("学生ID " + item.getStudentUserId() + " 课时同步失败：" + e.getMessage());
            }
        }
        return count;
    }

    /**
     * 判断考勤状态是否应消耗课时。
     */
    private boolean isConsumingStatus(AttendanceStatus status) {
        return status == AttendanceStatus.PRESENT || status == AttendanceStatus.LATE;
    }

    /**
     * 按签到时间推导出勤状态：超过开课时间 lateMinutes 分钟记为迟到。
     */
    private AttendanceStatus resolveCheckinStatus(AiClassSessionVO session, Date now) {
        Date start = buildBoundary(session.getSessionDate(), session.getStartTime());
        if (start != null && now.getTime() > start.getTime() + Math.max(lateMinutes, 0) * 60_000L) {
            return AttendanceStatus.LATE;
        }
        return AttendanceStatus.PRESENT;
    }

    /**
     * 判断用户是否为班级教师。
     */
    private boolean isClassTeacher(Long userId, Long classId) {
        if (userId == null || classId == null) {
            return false;
        }
        AiClass clazz = classMapper.selectByClassId(classId);
        return clazz != null && userId.equals(clazz.getTeacherUserId());
    }

    /**
     * 判断用户是否为班级在班成员。
     */
    private boolean isActiveMember(Long studentUserId, Long classId) {
        if (studentUserId == null || classId == null) {
            return false;
        }
        AiClassMember member = classMemberMapper.selectByClassAndStudent(classId, studentUserId);
        return member != null && member.getStatus() != null && MEMBER_STATUS_ACTIVE == member.getStatus().intValue();
    }

    /**
     * 签到前校验课时状态与时间窗。
     * <p>
     * 此前签到对 status 与时间完全不校验，导致：对已取消的课时签到并扣课时（无退款补偿）、
     * 对未来的课时提前签到、对早已结束的课时补签，使迟到/缺席统计失去意义。
     * <p>
     * 时间无法解析时不拦截（仅状态拦截），避免脏数据把正常签到卡死。
     *
     * @param session 课时
     * @throws ServiceException 已取消、尚未开始或已结束
     */
    private void validateSessionForCheckin(AiClassSessionVO session) {
        if (SESSION_STATUS_CANCELLED.equals(session.getStatus())) {
            throw new ServiceException("该课时已取消，无法签到");
        }
        Date now = new Date();
        Date start = buildBoundary(session.getSessionDate(), session.getStartTime());
        if (start != null && now.getTime() + CHECKIN_EARLY_MILLIS < start.getTime()) {
            throw new ServiceException("课程尚未开始，暂不能签到");
        }
        Date end = buildBoundary(session.getSessionDate(), session.getEndTime());
        if (end != null && now.getTime() > end.getTime()) {
            throw new ServiceException("课程已结束，签到已截止");
        }
    }

    /**
     * 把课时日期与 HH:mm[:ss] 时间拼成时间点，解析失败或数据缺失返回 null（表示跳过该边界）。
     *
     * @param sessionDate 课时日期
     * @param time        开始/结束时间文本
     * @return 时间点，无法计算时为 null
     */
    private Date buildBoundary(Date sessionDate, String time) {
        if (sessionDate == null || time == null || time.isBlank()) {
            return null;
        }
        try {
            java.time.LocalDate date = sessionDate.toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            java.time.LocalTime parsed = java.time.LocalTime.parse(time.trim());
            return Date.from(date.atTime(parsed).atZone(java.time.ZoneId.systemDefault()).toInstant());
        } catch (Exception ex) {
            return null;
        }
    }
}
