package com.ruoyi.aiedu.service.impl;

import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.AiSchedule;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;
import com.ruoyi.aiedu.exception.AiEduErrorCode;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.aiedu.mapper.AiClassSessionMapper;
import com.ruoyi.aiedu.mapper.AiScheduleMapper;
import com.ruoyi.aiedu.service.IAiClassSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AiClassSessionServiceImpl implements IAiClassSessionService {

    private final AiClassSessionMapper sessionMapper;
    private final AiScheduleMapper scheduleMapper;

    public AiClassSessionServiceImpl(AiClassSessionMapper sessionMapper, AiScheduleMapper scheduleMapper) {
        this.sessionMapper = sessionMapper;
        this.scheduleMapper = scheduleMapper;
    }

    /**
     * 根据 ID 查询课时详情。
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
     * 条件查询课时列表。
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
        if (!"SCHEDULED".equals(session.getStatus())) {
            throw new ServiceException(AiEduErrorCode.SESSION_ALREADY_STARTED.getMessage());
        }
        AiClassSession update = new AiClassSession();
        update.setSessionId(sessionId);
        update.setTopic(topic);
        update.setStatus("ONGOING");
        update.setActualStart(new Date());
        sessionMapper.updateSession(update);
        return sessionMapper.selectSessionById(sessionId);
    }

    /**
     * 结束上课，将课时状态由 ONGOING 变更为 COMPLETED。
     *
     * @param sessionId 课时ID
     * @return 更新后的课时视图对象
     * @throws ServiceException 课时不存在或已结束
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiClassSessionVO endSession(Long sessionId) {
        AiClassSessionVO session = selectSessionById(sessionId);
        if (!"ONGOING".equals(session.getStatus())) {
            throw new ServiceException(AiEduErrorCode.SESSION_ALREADY_ENDED.getMessage());
        }
        AiClassSession update = new AiClassSession();
        update.setSessionId(sessionId);
        update.setStatus("COMPLETED");
        update.setActualEnd(new Date());
        sessionMapper.updateSession(update);
        return sessionMapper.selectSessionById(sessionId);
    }

    /**
     * 取消课时，将课时状态变更为 CANCELLED（已完成课时不可取消）。
     *
     * @param sessionId 课时ID
     * @return 影响行数
     * @throws ServiceException 课时不存在或已完成
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelSession(Long sessionId) {
        AiClassSessionVO session = selectSessionById(sessionId);
        if ("COMPLETED".equals(session.getStatus())) {
            throw new ServiceException(AiEduErrorCode.SESSION_ALREADY_ENDED.getMessage());
        }
        AiClassSession update = new AiClassSession();
        update.setSessionId(sessionId);
        update.setStatus("CANCELLED");
        return sessionMapper.updateSession(update);
    }

    /**
     * 根据排课计划生成未来两周的课时记录（跳过已存在的课时）。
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
        LocalDate end = start.plusWeeks(2);
        List<AiClassSession> sessions = new ArrayList<>();
        LocalDate current = start;
        int targetWeekday = fullSchedule.getWeekday();
        while (!current.isAfter(end)) {
            if (current.getDayOfWeek().getValue() == targetWeekday) {
                LocalDate finalCurrent = current;
                boolean exists = sessionMapper.selectSessionsBySchedule(scheduleId).stream()
                        .anyMatch(s -> s.getSessionDate() != null
                                && s.getSessionDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate().equals(finalCurrent));
                if (!exists) {
                    AiClassSession session = new AiClassSession();
                    session.setScheduleId(scheduleId);
                    session.setClassId(fullSchedule.getClassId());
                    session.setTeacherUserId(fullSchedule.getTeacherUserId());
                    session.setSessionDate(java.sql.Date.valueOf(current));
                    session.setStartTime(fullSchedule.getStartTime());
                    session.setEndTime(fullSchedule.getEndTime());
                    session.setLocation(fullSchedule.getLocation());
                    session.setTopic("");
                    session.setStatus("SCHEDULED");
                    sessions.add(session);
                }
            }
            current = current.plusDays(1);
        }
        if (!sessions.isEmpty()) {
            return sessionMapper.batchInsertSessions(sessions);
        }
        return 0;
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
