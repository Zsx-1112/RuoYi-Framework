package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;

import java.util.List;

public interface AiClassSessionMapper {
    AiClassSessionVO selectSessionById(Long sessionId);

    List<AiClassSessionVO> selectSessionList(AiClassSession session);

    List<AiClassSessionVO> selectTodaySessions(Long teacherUserId);

    List<AiClassSessionVO> selectSessionsBySchedule(Long scheduleId);

    int insertSession(AiClassSession session);

    int updateSession(AiClassSession session);

    int deleteSessionById(Long sessionId);

    int batchInsertSessions(List<AiClassSession> sessions);
}
