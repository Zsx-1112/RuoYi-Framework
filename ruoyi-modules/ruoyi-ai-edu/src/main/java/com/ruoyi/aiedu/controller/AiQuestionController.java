package com.ruoyi.aiedu.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.aiedu.domain.dto.AiQuestionGenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionRegenerateDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionSaveBankDTO;
import com.ruoyi.aiedu.domain.dto.AiQuestionUpdateDTO;
import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;
import com.ruoyi.aiedu.limiter.AiRateLimiter;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiQuestionService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * AI出题接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/question")
public class AiQuestionController extends BaseController {
    @Autowired
    private IAiQuestionService questionService;

    @Autowired
    private IAiEntitlementService aiEntitlementService;

    @Autowired
    private AiRateLimiter aiRateLimiter;

    @PostMapping("/generate")
    public AjaxResult generate(@Validated @RequestBody AiQuestionGenerateDTO dto) {
        aiRateLimiter.enter("ai:question:generate");
        return success(questionService.generate(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @PostMapping("/regen")
    public AjaxResult regenerate(@Validated @RequestBody AiQuestionRegenerateDTO dto) {
        aiRateLimiter.enter("ai:question:generate");
        AiQuestionItemVO question = questionService.regenerate(SecurityUtils.getUserId(), SecurityUtils.getUsername(),
                dto);
        Map<String, Object> data = new HashMap<>(2);
        data.put("questionIndex", dto.getQuestionIndex());
        data.put("question", question);
        return success(data);
    }

    @PostMapping("/saveBank")
    public AjaxResult saveBank(@Validated @RequestBody AiQuestionSaveBankDTO dto) {
        return success(questionService.saveBank(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @GetMapping("/myBank")
    public AjaxResult myBank(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        return success(questionService.myBank(SecurityUtils.getUserId(), pageNum, pageSize));
    }

    @GetMapping("/detail/{recordId}")
    public AjaxResult detail(@PathVariable Long recordId) {
        return success(questionService.detail(SecurityUtils.getUserId(), recordId));
    }

    @PostMapping("/updateResult")
    public AjaxResult updateResult(@Validated @RequestBody AiQuestionUpdateDTO dto) {
        return success(questionService.updateResult(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @PostMapping("/bank/delete/{bankId}")
    public AjaxResult deleteBank(@PathVariable Long bankId) {
        questionService.deleteBankItem(SecurityUtils.getUserId(), bankId);
        return success();
    }

    @GetMapping("/export/check")
    public AjaxResult checkExport() {
        aiEntitlementService.checkExportRight(SecurityUtils.getUserId(), "EXPORT_QUESTION");
        return success(Boolean.TRUE);
    }
}
