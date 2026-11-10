package com.ruoyi.aiedu.service;

/**
 * 预警扫描引擎。
 *
 * <p>定时扫描所有启用了预警规则的班级，检测风险学生并生成预警记录 + SSE 推送。
 *
 * @author ruoyi
 */
public interface IAiWarningCheckerService {

    /**
     * 扫描全部教师的全部启用班级（定时任务调用）。
     *
     * @return 本次生成的预警条数
     */
    int scanAllClasses();

    /**
     * 扫描指定班级。
     *
     * @param classId       班级ID
     * @param teacherUserId 教师用户ID，用于推送通知
     * @return 本次生成的预警条数
     */
    int scanClass(Long classId, Long teacherUserId);

    /**
     * 手动触发扫描：指定班级时校验归属；未指定时扫描当前教师的全部班级，管理员扫描全部班级。
     *
     * @param operatorUserId 操作人（教师/管理员）
     * @param classId        班级ID，可为空
     * @return 本次生成的预警条数
     */
    int scanManually(Long operatorUserId, Long classId);
}
