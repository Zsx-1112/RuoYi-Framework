package com.ruoyi.workflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.WfTaskExt;
import com.ruoyi.workflow.domain.dto.WfAddSignTaskDTO;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;
import com.ruoyi.workflow.service.IWfInstanceQueryService;
import com.ruoyi.workflow.service.IWfProcessService;
import com.ruoyi.workflow.service.IWfTaskQueryService;

/**
 * Approval tasks.
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/task")
public class WfTaskController extends BaseController {
    @Autowired
    private IWfProcessService wfProcessService;
    @Autowired
    private IWfTaskQueryService wfTaskQueryService;
    @Autowired
    private IWfInstanceQueryService wfInstanceQueryService;

    @RequiresPermissions("workflow:task:todo")
    @GetMapping("/todoList")
    public TableDataInfo todoList(WfTask query) {
        startPage();
        query.setAssigneeUserId(SecurityUtils.getUserId());
        List<WfTask> list = wfTaskQueryService.selectTodoList(query);
        return getDataTable(list);
    }

    @RequiresPermissions("workflow:task:done")
    @GetMapping("/doneList")
    public TableDataInfo doneList(WfTask query) {
        query.setAssigneeUserId(SecurityUtils.getUserId());
        List<WfTask> list = wfTaskQueryService.selectDoneList(query);
        return getDataTable(list);
    }

    @RequiresPermissions("workflow:task:complete")
    @Log(title = "任务审批", businessType = BusinessType.UPDATE)
    @PostMapping("/complete")
    public AjaxResult complete(@Validated @RequestBody WfCompleteTaskDTO dto) {
        wfProcessService.completeTask(dto, SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return success();
    }

    @RequiresPermissions("workflow:task:transfer")
    @Log(title = "任务转办", businessType = BusinessType.UPDATE)
    @PostMapping("/transfer")
    public AjaxResult transfer(@Validated @RequestBody WfTransferTaskDTO dto) {
        wfProcessService.transferTask(dto, SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return success();
    }

    @RequiresPermissions("workflow:task:return")
    @Log(title = "任务退回", businessType = BusinessType.UPDATE)
    @PostMapping("/return")
    public AjaxResult returnTask(@Validated @RequestBody WfReturnTaskDTO dto) {
        wfProcessService.returnTask(dto, SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return success();
    }

    @RequiresPermissions("workflow:task:addSign")
    @Log(title = "任务加签", businessType = BusinessType.UPDATE)
    @PostMapping("/addSign")
    public AjaxResult addSign(@Validated @RequestBody WfAddSignTaskDTO dto) {
        wfProcessService.addSignTask(dto, SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return success();
    }

    @RequiresPermissions("workflow:task:todo")
    @GetMapping("/returnNodes/{taskId}")
    public AjaxResult returnNodes(@PathVariable Long taskId) {
        return success(wfProcessService.listReturnableNodes(taskId, SecurityUtils.getUserId()));
    }

    @RequiresPermissions("workflow:instance:query")
    @GetMapping("/instanceHistory/{instanceId}")
    public AjaxResult instanceHistory(@PathVariable Long instanceId) {
        wfInstanceQueryService.checkInstanceViewer(instanceId, SecurityUtils.getUserId());
        return success(wfTaskQueryService.selectInstanceTaskHistory(instanceId));
    }

    @RequiresPermissions("workflow:instance:query")
    @GetMapping("/instanceOperationHistory/{instanceId}")
    public AjaxResult instanceOperationHistory(@PathVariable Long instanceId) {
        wfInstanceQueryService.checkInstanceViewer(instanceId, SecurityUtils.getUserId());
        List<WfTaskExt> list = wfTaskQueryService.selectInstanceTaskOperationHistory(instanceId);
        return success(list);
    }
}
