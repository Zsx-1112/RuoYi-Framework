package com.ruoyi.aiedu.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.AiPlanRight;
import com.ruoyi.aiedu.domain.dto.AiPlanSaveDTO;
import com.ruoyi.aiedu.service.IAiAdminPlanService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;

@RestController
@RequestMapping("/admin/plan")
public class AiAdminPlanController extends BaseController {

    @Autowired
    private IAiAdminPlanService aiAdminPlanService;

    @RequiresPermissions("aiedu:plan:list")
    @GetMapping("/list")
    public TableDataInfo list(AiPlan plan) {
        startPage();
        List<AiPlan> list = aiAdminPlanService.selectAllPlans(plan);
        return getDataTable(list);
    }

    @RequiresPermissions("aiedu:plan:query")
    @GetMapping("/{planId}")
    public AjaxResult getInfo(@PathVariable Long planId) {
        AiPlan plan = aiAdminPlanService.selectPlanById(planId);
        List<AiPlanRight> rights = aiAdminPlanService.selectRightsByPlanId(planId);
        AjaxResult result = success(plan);
        result.put("rights", rights);
        return result;
    }

    @RequiresPermissions("aiedu:plan:add")
    @Log(title = "套餐管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody AiPlan plan) {
        plan.setCreateBy(SecurityUtils.getUsername());
        return toAjax(aiAdminPlanService.insertPlan(plan));
    }

    @RequiresPermissions("aiedu:plan:edit")
    @Log(title = "套餐管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody AiPlan plan) {
        plan.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(aiAdminPlanService.updatePlan(plan));
    }

    @RequiresPermissions("aiedu:plan:edit")
    @Log(title = "套餐管理", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public AjaxResult editStatus(@RequestBody AiPlan plan) {
        return toAjax(aiAdminPlanService.updatePlanStatus(plan.getPlanId(), plan.getStatus(), SecurityUtils.getUsername()));
    }

    @RequiresPermissions("aiedu:plan:save")
    @Log(title = "套餐管理(含权益)", businessType = BusinessType.UPDATE)
    @PostMapping("/full")
    public AjaxResult saveFull(@RequestBody AiPlanSaveDTO dto) {
        dto.getPlan().setCreateBy(SecurityUtils.getUsername());
        dto.getPlan().setUpdateBy(SecurityUtils.getUsername());
        aiAdminPlanService.savePlanWithRights(dto.getPlan(), dto.getRights());
        return success();
    }
}
