package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.aiedu.domain.dto.AiEssayCorrectDTO;
import com.ruoyi.aiedu.domain.dto.AiEssayUpdateDTO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiEssayService;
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
}
