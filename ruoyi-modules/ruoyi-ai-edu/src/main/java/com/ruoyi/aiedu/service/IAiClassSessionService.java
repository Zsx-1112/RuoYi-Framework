package com.ruoyi.aiedu.service;

import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;

import java.util.List;

public interface IAiClassSessionService {
    AiClassSessionVO selectSessionById(Long sessionId);

    List<AiClassSessionVO> selectSessionList(AiClassSession session);

    List<AiClassSessionVO> selectTodaySessions(Long teacherUserId);

    AiClassSessionVO startSession(Long sessionId, String topic);

    AiClassSessionVO endSession(Long sessionId);

    int cancelSession(Long sessionId);

    int generateSessionsFromSchedule(Long scheduleId);
}
