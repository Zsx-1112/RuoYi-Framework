package com.ruoyi.aiedu.mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiWarningRecord;

/**
 * 预警记录 Mapper。
 *
 * @author ruoyi
 */
public interface AiWarningRecordMapper {
    AiWarningRecord selectByRecordId(@Param("recordId") Long recordId);

    List<Map<String, Object>> selectOverviewByTeacher(@Param("teacherUserId") Long teacherUserId);

    List<Map<String, Object>> selectWarningList(@Param("teacherUserId") Long teacherUserId,
                                                @Param("classId") Long classId, @Param("ruleType") String ruleType,
                                                @Param("severity") String severity, @Param("status") String status);

    Map<String, Object> selectWarningDetail(@Param("recordId") Long recordId);

    int insertAiWarningRecord(AiWarningRecord record);

    /**
     * 处理/忽略预警：仅在未读或已读状态下允许流转。
     */
    int updateStatus(@Param("recordId") Long recordId, @Param("status") String status,
                     @Param("handledBy") String handledBy, @Param("handleTime") Date handleTime,
                     @Param("handleNote") String handleNote);

    /**
     * 标记单条预警为已读（仅 UNREAD 有效）。
     */
    int markRead(@Param("recordId") Long recordId);

    /**
     * 批量标记当前教师的预警为已读，可限定班级。
     *
     * @return 更新条数
     */
    int markAllReadByTeacher(@Param("teacherUserId") Long teacherUserId, @Param("classId") Long classId);

    int countUnreadByTeacher(@Param("teacherUserId") Long teacherUserId);

    // ========== 扫描引擎专用 ==========

    /**
     * 提交率低于阈值的风险学生
     */
    List<Map<String, Object>> scanLowSubmissionRate(@Param("classId") Long classId,
                                                    @Param("threshold") Double threshold);

    /**
     * 成绩低于阈值的学生
     */
    List<Map<String, Object>> scanLowScore(@Param("classId") Long classId,
                                           @Param("threshold") Double threshold);

    /**
     * 近 N 次作业均分持续下降的学生
     */
    List<Map<String, Object>> scanScoreDrop(@Param("classId") Long classId,
                                            @Param("consecutiveTimes") Integer consecutiveTimes);

    /**
     * 连续缺交作业的学生
     */
    List<Map<String, Object>> scanMissDeadline(@Param("classId") Long classId,
                                               @Param("consecutiveTimes") Integer consecutiveTimes);

    /**
     * 检查最近是否已生成过同类预警
     */
    int countRecentByRule(@Param("classId") Long classId, @Param("ruleType") String ruleType,
                          @Param("studentUserId") Long studentUserId, @Param("since") Date since);
}
