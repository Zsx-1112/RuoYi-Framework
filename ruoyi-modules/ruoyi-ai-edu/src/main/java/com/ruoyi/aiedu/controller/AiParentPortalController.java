package com.ruoyi.aiedu.controller;

import com.ruoyi.aiedu.service.IAiParentPortalService;
import com.ruoyi.aiedu.service.IAiParentStudentService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 家长端：我的孩子与学习概览。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/parent-portal")
public class AiParentPortalController extends BaseController {

    private final IAiParentPortalService parentPortalService;
    private final IAiParentStudentService parentStudentService;

    public AiParentPortalController(IAiParentPortalService parentPortalService,
                                    IAiParentStudentService parentStudentService) {
        this.parentPortalService = parentPortalService;
        this.parentStudentService = parentStudentService;
    }

    /**
     * 当前用户的家校身份：是否学生、可申请绑定、孩子数与待确认数。
     */
    @GetMapping("/identity")
    public AjaxResult identity() {
        return success(parentPortalService.identity(SecurityUtils.getUserId()));
    }

    /**
     * 我已确认生效的孩子列表。
     */
    @GetMapping("/children")
    public AjaxResult children() {
        return success(parentStudentService.selectMyChildren());
    }

    /**
     * 某个孩子的学习概览：课时、近期课程、考勤、待办作业、未读通知。
     */
    @GetMapping("/children/{studentUserId}/overview")
    public AjaxResult overview(@PathVariable Long studentUserId) {
        return success(parentPortalService.childOverview(SecurityUtils.getUserId(), studentUserId));
    }
}
