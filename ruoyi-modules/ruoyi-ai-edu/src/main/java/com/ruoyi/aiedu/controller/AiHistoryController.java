package com.ruoyi.aiedu.controller;

import com.ruoyi.aiedu.domain.dto.AiHistoryQueryDTO;
import com.ruoyi.aiedu.service.IAiHistoryService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * AI历史记录接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/history")
public class AiHistoryController extends BaseController {

    @Resource
    private IAiHistoryService aiHistoryService;

    @GetMapping("/page")
    public AjaxResult page(AiHistoryQueryDTO queryDTO) {
        Long userId = SecurityUtils.getUserId();
        return success(aiHistoryService.queryHistory(queryDTO, userId));
    }

    @GetMapping("/recent")
    public AjaxResult recent(@RequestParam(value = "limit", required = false) Integer limit) {
        Long userId = SecurityUtils.getUserId();
        return success(aiHistoryService.queryRecentList(userId, limit));
    }
}
