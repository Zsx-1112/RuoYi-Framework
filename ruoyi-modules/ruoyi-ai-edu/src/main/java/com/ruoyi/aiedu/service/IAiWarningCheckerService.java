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
     * 扫描全部教师的全部班级。由 Quartz 定时任务调度。
     */
    void scanAllClasses();

    /**
     * 扫描指定班级。
     */
    void scanClass(Long classId, Long teacherUserId);
}
