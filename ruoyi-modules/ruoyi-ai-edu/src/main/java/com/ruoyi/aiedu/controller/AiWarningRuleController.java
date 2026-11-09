package com.ruoyi.aiedu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.dto.AiWarningRuleCreateDTO;
import com.ruoyi.aiedu.domain.dto.AiWarningRuleUpdateDTO;
import com.ruoyi.aiedu.service.IAiWarningRuleService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.utils.SecurityUtils;

/**
 * 预警规则接口。
 *
 * @author ruoyi
 */
@RestController
public class AiWarningRuleController extends BaseController {

    @Autowired
    private IAiWarningRuleService aiWarningRuleService;

    @GetMapping("/teacher/warning/rule/list")
    public AjaxResult list(@RequestParam(required = false) Long classId) {
        return success(aiWarningRuleService.listRules(SecurityUtils.getUserId(), classId));
    }

    @GetMapping("/teacher/warning/rule/{ruleId}")
    public AjaxResult get(@PathVariable Long ruleId) {
        return success(aiWarningRuleService.getRule(SecurityUtils.getUserId(), ruleId));
    }

    @PostMapping("/teacher/warning/rule")
    public AjaxResult create(@Validated @RequestBody AiWarningRuleCreateDTO dto) {
        return success(aiWarningRuleService.createRule(
                SecurityUtils.getUserId(), SecurityUtils.getUsername(), dto));
    }

    @PutMapping("/teacher/warning/rule/{ruleId}")
    public AjaxResult update(@PathVariable Long ruleId,
                             @Validated @RequestBody AiWarningRuleUpdateDTO dto) {
        return success(aiWarningRuleService.updateRule(SecurityUtils.getUserId(), ruleId, dto));
    }

    @PutMapping("/teacher/warning/rule/{ruleId}/toggle")
    public AjaxResult toggle(@PathVariable Long ruleId,
                             @RequestParam(defaultValue = "1") String enabled) {
        aiWarningRuleService.toggleRule(SecurityUtils.getUserId(), ruleId, enabled);
        return success();
    }

    @DeleteMapping("/teacher/warning/rule/{ruleId}")
    public AjaxResult delete(@PathVariable Long ruleId) {
        aiWarningRuleService.deleteRule(SecurityUtils.getUserId(), ruleId);
        return success();
    }
}
