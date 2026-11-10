package com.ruoyi.aiedu.service;

import java.util.Map;

/**
 * 家长端聚合服务。
 *
 * @author ruoyi
 */
public interface IAiParentPortalService {

    /**
     * 家长查看某个孩子的学习概览：课时、近期课程、考勤、待办作业与未读通知。
     *
     * @param parentUserId  当前登录用户
     * @param studentUserId 孩子（学生）用户ID
     * @return 概览数据
     */
    Map<String, Object> childOverview(Long parentUserId, Long studentUserId);

    /**
     * 当前用户在家校关系中的身份：是否学生账号、已确认孩子数、待确认申请数。
     * <p>前端据此决定显示「申请绑定」还是「我的孩子」，避免学生账号看到家长的申请表单。</p>
     */
    Map<String, Object> identity(Long userId);
}
