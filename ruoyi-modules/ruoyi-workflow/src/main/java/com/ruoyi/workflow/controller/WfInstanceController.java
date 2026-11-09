package com.ruoyi.workflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Hidden;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.api.domain.WfStartProcessDTO;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.dto.WfStartProcessBody;
import com.ruoyi.workflow.service.IWfInstanceQueryService;
import com.ruoyi.workflow.service.IWfProcessService;

/**
 * Process instances.
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/instance")
public class WfInstanceController extends BaseController {
    @Autowired
    private IWfProcessService wfProcessService;
    @Autowired
    private IWfInstanceQueryService wfInstanceQueryService;

    @RequiresPermissions("workflow:instance:start")
    @PostMapping("/start")
    public AjaxResult start(@Validated @RequestBody WfStartProcessBody body) {
        Long id = wfProcessService.startProcess(body.getDefKey(), body.getBusinessType(), body.getBusinessKey(),
                body.getTitle(), body.getVariablesJson(), SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return AjaxResult.success(id);
    }

    @Hidden
    @InnerAuth
    @PostMapping("/startInner")
    public R<Long> startInner(@Validated @RequestBody WfStartProcessDTO dto) {
        Long id = wfProcessService.startProcess(dto.getDefKey(), dto.getBusinessType(), dto.getBusinessKey(),
                dto.getTitle(), dto.getVariablesJson(), dto.getStartUserId(), "inner");
        return R.ok(id);
    }

    @RequiresPermissions("workflow:instance:myList")
    @GetMapping("/myList")
    public TableDataInfo myList(WfInstance query) {
        query.setStartUserId(SecurityUtils.getUserId());
        List<WfInstance> list = wfInstanceQueryService.selectMyInstances(query);
        return getDataTable(list);
    }

    @RequiresPermissions("workflow:instance:query")
    @GetMapping("/{instanceId}")
    public AjaxResult getInfo(@PathVariable Long instanceId) {
        wfInstanceQueryService.checkInstanceViewer(instanceId, SecurityUtils.getUserId());
        return success(wfInstanceQueryService.selectWfInstanceById(instanceId));
    }

    @RequiresPermissions("workflow:instance:cancel")
    @Log(title = "流程实例撤回", businessType = BusinessType.UPDATE)
    @PutMapping("/cancel/{instanceId}")
    public AjaxResult cancel(@PathVariable Long instanceId) {
        return toAjax(wfInstanceQueryService.cancelByStarter(instanceId, SecurityUtils.getUserId(),
                SecurityUtils.getUsername()));
    }
}
