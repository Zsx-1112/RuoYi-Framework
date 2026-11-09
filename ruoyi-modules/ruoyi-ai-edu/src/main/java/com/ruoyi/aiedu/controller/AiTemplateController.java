package com.ruoyi.aiedu.controller;

import com.ruoyi.aiedu.domain.dto.AiTemplateQueryDTO;
import com.ruoyi.aiedu.domain.dto.AiTemplateSaveDTO;
import com.ruoyi.aiedu.domain.dto.AiTemplateUseDTO;
import com.ruoyi.aiedu.service.IAiTemplateService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/template")
public class AiTemplateController extends BaseController {

    @Resource
    private IAiTemplateService aiTemplateService;

    @GetMapping("/list")
    public AjaxResult list(AiTemplateQueryDTO queryDTO) {
        return success(aiTemplateService.listTemplates(SecurityUtils.getUserId(), queryDTO));
    }

    @GetMapping("/detail/{templateId}")
    public AjaxResult detail(@PathVariable Long templateId) {
        return success(aiTemplateService.detailTemplate(SecurityUtils.getUserId(), templateId));
    }

    @GetMapping("/latest")
    public AjaxResult latest(AiTemplateQueryDTO queryDTO) {
        return success(aiTemplateService.latestTemplate(SecurityUtils.getUserId(), queryDTO.getModuleType()));
    }

    @GetMapping("/recent")
    public AjaxResult recent(AiTemplateQueryDTO queryDTO) {
        return success(aiTemplateService.recentTemplates(SecurityUtils.getUserId(), queryDTO.getModuleType(), queryDTO.getLimit()));
    }

    @PostMapping("/save")
    public AjaxResult save(@Valid @RequestBody AiTemplateSaveDTO dto) {
        return success(aiTemplateService.saveTemplate(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @PostMapping("/use")
    public AjaxResult use(@Valid @RequestBody AiTemplateUseDTO dto) {
        return success(aiTemplateService.useTemplate(SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }
}
