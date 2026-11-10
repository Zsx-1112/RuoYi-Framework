package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiLessonAdjustLog;

/**
 * 班级课时账户服务。
 *
 * @author ruoyi
 */
public interface IAiLessonAccountService {

    /**
     * 调整学生在班级中的课时。
     *
     * @param classId       班级ID
     * @param studentUserId 学生ID
     * @param changeLessons 变更课时（正数充值，负数扣减）
     * @param remark        备注
     * @param operatorUserId 操作人
     * @return 影响行数
     */
    int adjustLesson(Long classId, Long studentUserId, Integer changeLessons, String remark, Long operatorUserId);

    /**
     * 查询课时调整流水。
     *
     * @param classId       班级ID
     * @param studentUserId 学生ID
     * @param operatorUserId 操作人
     * @return 流水列表
     */
    List<AiLessonAdjustLog> selectLogs(Long classId, Long studentUserId, Long operatorUserId);
}
