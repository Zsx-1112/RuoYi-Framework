package com.ruoyi.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.service.ISysSearchService;

/**
 * 全局搜索控制器
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/search")
public class SysSearchController extends BaseController {

    @Autowired
    private ISysSearchService searchService;

    /**
     * 全局搜索
     *
     * @param keyword  搜索关键词
     * @param type     搜索类型: all, log, login, notice, user, workflow
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 搜索结果
     */
    @RequiresPermissions("system:search:list")
    @GetMapping
    public AjaxResult search(
            @RequestParam(value = "keyword") String keyword,
            @RequestParam(value = "type", required = false, defaultValue = "all") String type,
            @RequestParam(value = "pageNum", required = false, defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") int pageSize) {
        return searchService.search(keyword, type, pageNum, pageSize);
    }
}
