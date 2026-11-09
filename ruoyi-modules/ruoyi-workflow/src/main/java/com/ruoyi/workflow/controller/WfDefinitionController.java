package com.ruoyi.workflow.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.dto.WfValidateGraphBody;
import com.ruoyi.workflow.service.IWfDefinitionService;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableBpmnSupport;

/**
 * Process definitions.
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/definition")
public class WfDefinitionController extends BaseController {
    @Autowired
    private IWfDefinitionService wfDefinitionService;

    @RequiresPermissions("workflow:definition:list")
    @GetMapping("/list")
    public TableDataInfo list(WfDefinition query) {
        startPage();
        List<WfDefinition> list = wfDefinitionService.selectWfDefinitionList(query);
        return getDataTable(list);
    }

    @RequiresPermissions("workflow:definition:query")
    @GetMapping("/{defId}")
    public AjaxResult getInfo(@PathVariable Long defId) {
        return success(wfDefinitionService.selectWfDefinitionByDefId(defId));
    }

    @RequiresPermissions("workflow:definition:add")
    @Log(title = "WfDefinition", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody WfDefinition def) {
        def.setCreateBy(SecurityUtils.getUsername());
        return toAjax(wfDefinitionService.insertWfDefinition(def));
    }

    @RequiresPermissions("workflow:definition:edit")
    @Log(title = "WfDefinition", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody WfDefinition def) {
        def.setUpdateBy(SecurityUtils.getUsername());
        return toAjax(wfDefinitionService.updateWfDefinition(def));
    }

    @RequiresPermissions("workflow:definition:publish")
    @Log(title = "流程定义发布", businessType = BusinessType.UPDATE)
    @PutMapping("/{defId}/publish")
    public AjaxResult publish(@PathVariable Long defId) {
        return toAjax(wfDefinitionService.publishDefinition(defId, SecurityUtils.getUsername()));
    }

    @RequiresPermissions("workflow:definition:publish")
    @Log(title = "流程定义归档", businessType = BusinessType.UPDATE)
    @PutMapping("/{defId}/archive")
    public AjaxResult archive(@PathVariable Long defId) {
        return toAjax(wfDefinitionService.archiveDefinition(defId, SecurityUtils.getUsername()));
    }

    @RequiresPermissions("workflow:definition:publish")
    @Log(title = "流程定义创建新版本", businessType = BusinessType.INSERT)
    @PostMapping("/{defId}/draftVersion")
    public AjaxResult createDraftVersion(@PathVariable Long defId) {
        Long newDefId = wfDefinitionService.createDraftVersion(defId, SecurityUtils.getUsername());
        return success(newDefId);
    }

    @RequiresPermissions("workflow:definition:query")
    @PostMapping("/validate")
    public AjaxResult validateGraph(@Validated @RequestBody WfValidateGraphBody body) {
        return success(wfDefinitionService.validateGraph(body));
    }

    @RequiresPermissions("workflow:definition:query")
    @GetMapping("/bpmnTemplate")
    public AjaxResult bpmnTemplate(@RequestParam String defKey,
                                   @RequestParam(required = false) String name) {
        Map<String, Object> result = new HashMap<>(2);
        result.put("content", WfFlowableBpmnSupport.defaultTemplate(defKey,
                StringUtils.defaultIfEmpty(name, defKey)));
        return success(result);
    }

    @RequiresPermissions("workflow:definition:remove")
    @Log(title = "WfDefinition", businessType = BusinessType.DELETE)
    @DeleteMapping("/{defIds}")
    public AjaxResult remove(@PathVariable Long[] defIds) {
        return toAjax(wfDefinitionService.deleteWfDefinitionByDefIds(defIds));
    }
}
