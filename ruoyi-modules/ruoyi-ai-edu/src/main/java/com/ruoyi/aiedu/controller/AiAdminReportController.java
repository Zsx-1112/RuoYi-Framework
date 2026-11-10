package com.ruoyi.aiedu.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.AiReconDiff;
import com.ruoyi.aiedu.domain.vo.AiLessonLedgerVO;
import com.ruoyi.aiedu.domain.vo.AiReportSummaryVO;
import com.ruoyi.aiedu.service.IAiAdminReportService;
import com.ruoyi.aiedu.util.AiExportUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 后台运营报表与订单对账接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/admin/report")
public class AiAdminReportController extends BaseController {

    private final IAiAdminReportService reportService;

    public AiAdminReportController(IAiAdminReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 区间营收汇总（合计 + 每日明细 + 渠道拆分）。
     */
    @RequiresPermissions("aiedu:report:list")
    @GetMapping("/summary")
    public AjaxResult summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        AiReportSummaryVO summary = reportService.summary(startDate, endDate);
        return success(summary);
    }

    /**
     * 班级课时台账。
     */
    @RequiresPermissions("aiedu:report:list")
    @GetMapping("/ledger")
    public AjaxResult ledger() {
        List<AiLessonLedgerVO> ledger = reportService.lessonLedger();
        return success(ledger);
    }

    /**
     * 查询某日对账差异。
     */
    @RequiresPermissions("aiedu:report:list")
    @GetMapping("/recon")
    public AjaxResult recon(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String status) {
        return success(reportService.listDiffs(date, status));
    }

    /**
     * 立即执行对账（默认昨天）。
     */
    @RequiresPermissions("aiedu:report:recon")
    @PostMapping("/recon/run")
    public AjaxResult runRecon(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        int count = reportService.runReconcile(date, SecurityUtils.getUsername());
        AjaxResult result = success();
        result.put("diffCount", count);
        return result;
    }

    /**
     * 忽略一条对账差异。
     */
    @RequiresPermissions("aiedu:report:recon")
    @PostMapping("/recon/{diffId}/ignore")
    public AjaxResult ignore(@PathVariable Long diffId) {
        return toAjax(reportService.ignoreDiff(diffId, SecurityUtils.getUsername()));
    }

    /**
     * 导出订单流水。
     */
    @RequiresPermissions("aiedu:report:export")
    @PostMapping("/export/orders")
    public ResponseEntity<byte[]> exportOrders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String channel) {
        return AiExportUtils.respond(reportService.exportOrders(startDate, endDate, channel));
    }

    /**
     * 导出某日对账差异。
     */
    @RequiresPermissions("aiedu:report:export")
    @PostMapping("/export/recon")
    public ResponseEntity<byte[]> exportRecon(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return AiExportUtils.respond(reportService.exportDiffs(date));
    }
}
