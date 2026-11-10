package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.dto.AiWarningHandleDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiWarningCheckerService;
import com.ruoyi.aiedu.service.IAiWarningRecordService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 预警记录接口。
 *
 * @author ruoyi
 */
@RestController
public class AiWarningRecordController extends BaseController {

    @Autowired
    private IAiWarningRecordService aiWarningRecordService;

    @Autowired
    private IAiWarningCheckerService aiWarningCheckerService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @GetMapping("/teacher/warning/overview")
    public AjaxResult overview() {
        return success(aiWarningRecordService.overview(SecurityUtils.getUserId()));
    }

    @GetMapping("/teacher/warning/list")
    public AjaxResult list(@RequestParam(required = false) Long classId,
                           @RequestParam(required = false) String ruleType,
                           @RequestParam(required = false) String severity,
                           @RequestParam(required = false) String status) {
        return success(aiWarningRecordService.listRecords(
                SecurityUtils.getUserId(), classId, ruleType, severity, status));
    }

    @GetMapping("/teacher/warning/detail/{recordId}")
    public AjaxResult detail(@PathVariable Long recordId) {
        return success(aiWarningRecordService.getDetail(SecurityUtils.getUserId(), recordId));
    }

    @PostMapping("/teacher/warning/{recordId}/handle")
    public AjaxResult handle(@PathVariable Long recordId,
                             @RequestBody(required = false) AiWarningHandleDTO dto) {
        String note = dto != null ? dto.getHandleNote() : "";
        aiWarningRecordService.handleRecord(SecurityUtils.getUserId(), recordId, note);
        return success();
    }

    /**
     * 标记为误报/忽略，不再计入未处理。
     */
    @PostMapping("/teacher/warning/{recordId}/ignore")
    public AjaxResult ignore(@PathVariable Long recordId,
                             @RequestBody(required = false) AiWarningHandleDTO dto) {
        String note = dto != null ? dto.getHandleNote() : "";
        aiWarningRecordService.ignoreRecord(SecurityUtils.getUserId(), recordId, note);
        return success();
    }

    /**
     * 标记单条预警为已读（详情页打开时调用）。
     */
    @PostMapping("/teacher/warning/{recordId}/read")
    public AjaxResult read(@PathVariable Long recordId) {
        aiWarningRecordService.markRead(SecurityUtils.getUserId(), recordId);
        return success();
    }

    /**
     * 批量标记已读，可限定班级。
     */
    @PostMapping("/teacher/warning/read-all")
    public AjaxResult readAll(@RequestParam(required = false) Long classId) {
        return success(aiWarningRecordService.markAllRead(SecurityUtils.getUserId(), classId));
    }

    /**
     * 手动触发扫描：教师扫描自己的班级（可指定 classId），管理员扫描全部班级。
     *
     * @return 本次生成的预警条数
     */
    @PostMapping("/teacher/warning/scan")
    public AjaxResult scan(@RequestParam(required = false) Long classId) {
        aiRateLimiter.enter("ai:teacher:warning:scan");
        return success(aiWarningCheckerService.scanManually(SecurityUtils.getUserId(), classId));
    }

    @GetMapping("/teacher/warning/unreadCount")
    public AjaxResult unreadCount() {
        return success(aiWarningRecordService.countUnread(SecurityUtils.getUserId()));
    }
}
