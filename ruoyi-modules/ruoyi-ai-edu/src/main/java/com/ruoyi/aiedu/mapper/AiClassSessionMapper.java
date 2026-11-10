package com.ruoyi.aiedu.mapper;

import com.ruoyi.aiedu.domain.AiClassSession;
import com.ruoyi.aiedu.domain.vo.AiClassSessionVO;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Param;

public interface AiClassSessionMapper {
    AiClassSessionVO selectSessionById(Long sessionId);

    List<AiClassSessionVO> selectSessionList(AiClassSession session);

    List<AiClassSessionVO> selectTodaySessions(Long teacherUserId);

    List<AiClassSessionVO> selectSessionsBySchedule(Long scheduleId);

    int insertSession(AiClassSession session);

    int updateSession(AiClassSession session);

    int deleteSessionById(Long sessionId);

    int batchInsertSessions(List<AiClassSession> sessions);

    /**
     * 查询排课在未来尚未开始的课时。
     */
    List<AiClassSession> selectFutureScheduledBySchedule(@Param("scheduleId") Long scheduleId,
                                                         @Param("fromDate") Date fromDate);

    /**
     * 删除排课在未来尚未开始的课时（排课改期/删除时使用）。
     */
    int deleteFutureScheduledBySchedule(@Param("scheduleId") Long scheduleId,
                                        @Param("fromDate") Date fromDate);

    /**
     * 删除班级在未来尚未开始的课时（班级解散时使用）。
     */
    int deleteFutureScheduledByClassId(@Param("classId") Long classId,
                                       @Param("fromDate") Date fromDate);

    /**
     * 排课时间/地点变更后，同步未来尚未开始的课时。
     */
    int updateFutureSessionsBySchedule(@Param("scheduleId") Long scheduleId,
                                       @Param("fromDate") Date fromDate,
                                       @Param("startTime") String startTime,
                                       @Param("endTime") String endTime,
                                       @Param("location") String location,
                                       @Param("teacherUserId") Long teacherUserId);
}
