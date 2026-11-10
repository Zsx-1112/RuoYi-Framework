package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.aiedu.domain.dto.AiEssayCorrectDTO;
import com.ruoyi.aiedu.domain.dto.AiEssayUpdateDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiEssayService;
import com.ruoyi.aiedu.service.IAiExportService;
import com.ruoyi.aiedu.util.AiExportUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * AI作文批改接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/essay")
public class AiEssayController extends BaseController {
    @Autowired
    private IAiEssayService essayService;

    @Autowired
    private IAiEntitlementService aiEntitlementService;

    @Autowired
    private IAiExportService exportService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @PostMapping("/correct")
    public AjaxResult correct(@Validated @RequestBody AiEssayCorrectDTO dto) {
        aiRateLimiter.enter("ai:essay:correct");
        return success(essayService.correct(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/detail/{recordId}")
    public AjaxResult detail(@PathVariable Long recordId) {
        return success(essayService.detail(SecurityUtils.getUserId(), recordId));
    }

    @PostMapping("/updateResult")
    public AjaxResult updateResult(@Validated @RequestBody AiEssayUpdateDTO dto) {
        return success(essayService.updateResult(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/export/check")
    public AjaxResult checkExport() {
        aiEntitlementService.checkExportRight(SecurityUtils.getUserId(), "EXPORT_ESSAY");
        return success(Boolean.TRUE);
    }

    /**
     * 服务端导出作文批改报告（权益校验与文件生成在同一次请求内完成）。
     *
     * @param recordId 作文记录ID
     * @param template 模板：teacher（默认，教师版批改报告）/ parent（家长版成长报告）
     * @param format   文件格式：doc（默认）或 txt
     * @return 下载响应
     */
    @GetMapping("/export/{recordId}")
    public ResponseEntity<byte[]> export(@PathVariable Long recordId,
                                         @RequestParam(defaultValue = "teacher") String template,
                                         @RequestParam(defaultValue = "doc") String format) {
        return AiExportUtils.respond(
                exportService.exportEssay(SecurityUtils.getUserId(), recordId, template, format));
    }
}
