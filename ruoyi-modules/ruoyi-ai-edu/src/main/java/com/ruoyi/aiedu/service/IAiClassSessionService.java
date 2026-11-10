package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;

import java.util.List;

public interface IAiClassSessionService {

    /**
     * 学生/家长课表。
     *
     * @param userId  当前用户ID
     * @param classId 班级ID（可选）
     * @param date    日期（可选）
     * @return 课时列表
     */
    List<com.ruoyi.aiedu.domain.vo.AiClassSessionVO> selectStudentSessionList(Long userId, Long classId, java.util.Date date);

    /**
     * 学生/家长查看课时详情。
     */
    com.ruoyi.aiedu.domain.vo.AiClassSessionVO selectStudentSessionById(Long sessionId, Long userId);

    /**
     * 定时任务：滚动生成所有启用排课的课时。
     */
    int generateRollingSessions();
    AiClassSessionVO selectSessionById(Long sessionId);

    List<AiClassSessionVO> selectSessionList(AiClassSession session);

    List<AiClassSessionVO> selectTodaySessions(Long teacherUserId);

    AiClassSessionVO startSession(Long sessionId, String topic);

    AiClassSessionVO endSession(Long sessionId);

    int cancelSession(Long sessionId);

    int generateSessionsFromSchedule(Long scheduleId);
}
