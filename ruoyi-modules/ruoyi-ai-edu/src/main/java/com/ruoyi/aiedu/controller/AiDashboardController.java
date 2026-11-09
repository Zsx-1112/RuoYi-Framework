package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.aiedu.service.IAiDashboardService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * AI教育首页概览接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/dashboard")
public class AiDashboardController extends BaseController {
    @Autowired
    private IAiDashboardService dashboardService;

    @GetMapping("/overview")
    public AjaxResult overview() {
        return success(dashboardService.overview(SecurityUtils.getUserId()));
    }
}
