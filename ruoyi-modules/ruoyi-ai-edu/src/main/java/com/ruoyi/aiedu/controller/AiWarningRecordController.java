package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.dto.AiWarningHandleDTO;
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

    @GetMapping("/teacher/warning/unreadCount")
    public AjaxResult unreadCount() {
        return success(aiWarningRecordService.countUnread(SecurityUtils.getUserId()));
    }
}
