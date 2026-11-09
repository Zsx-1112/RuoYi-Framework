package com.ruoyi.system.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.service.ISysDashboardService;

/**
 * Home dashboard API (aggregated statistics).
 */
@RestController
@RequestMapping("/dashboard")
public class SysDashboardController extends BaseController {
    @Autowired
    private ISysDashboardService dashboardService;

    /**
     * Summary for charts: users, logins, online, oper logs, trends.
     *
     * @param trendDays 7 or 30
     */
    @RequiresPermissions("system:user:list")
    @GetMapping("/summary")
    public AjaxResult summary(@RequestParam(value = "trendDays", defaultValue = "7") int trendDays) {
        Map<String, Object> data = dashboardService.getSummary(trendDays);
        return success(data);
    }
}
