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
     * 交易驱动的课时变更（购课入账 / 退款回冲）。
     *
     * <p>与 {@link #adjustLesson} 的区别：调用方是支付回调、模拟支付、退款流程，
     * 不存在「教师或管理员」这个操作人，因此不做人员权限校验，
     * 但仍校验学生是否在班、余额是否会变成负数，并照常写课时流水。</p>
     *
     * @param classId       班级ID
     * @param studentUserId 学生ID
     * @param changeLessons 变更课时（正数入账，负数回冲）
     * @param changeType    流水类型（PURCHASE / REFUND）
     * @param remark        备注
     * @param operator      操作人账号
     * @return 影响行数，0 表示学生不在班或余额不足
     */
    int applyTradeAdjust(Long classId, Long studentUserId, Integer changeLessons, String changeType,
                         String remark, String operator);

    /**
     * 查询学生在指定班级的课时账户快照。
     *
     * @param classId       班级ID
     * @param studentUserId 学生ID
     * @return 成员记录（含课时余额），不在班时为 null
     */
    com.ruoyi.aiedu.domain.AiClassMember selectMember(Long classId, Long studentUserId);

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
