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

    /**
     * 手动触发滚动生成课时。
     *
     * <p>管理员或系统触发时生成全部排课；教师只能生成自己所带班级的课时，
     * 避免拥有权限码的教师写入其他班级的课时数据。</p>
     *
     * @param operatorUserId 操作人用户ID，{@code null} 表示系统任务
     * @return 新增课时总数
     */
    int generateRollingSessions(Long operatorUserId);
    AiClassSessionVO selectSessionById(Long sessionId);

    List<AiClassSessionVO> selectSessionList(AiClassSession session);

    List<AiClassSessionVO> selectTodaySessions(Long teacherUserId);

    AiClassSessionVO startSession(Long sessionId, String topic);

    AiClassSessionVO endSession(Long sessionId);

    int cancelSession(Long sessionId);

    int generateSessionsFromSchedule(Long scheduleId);
}
