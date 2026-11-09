package com.ruoyi.workflow.service.engine.flowable;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * Mirrors Flowable runtime tasks into wf_task for API/query compatibility.
 */
@Component
public class WfFlowableTaskMirror {

    private static final Logger log = LoggerFactory.getLogger(WfFlowableTaskMirror.class);

    private final TaskService taskService;
    private final WfTaskMapper wfTaskMapper;
    private final WfTaskLifecycleSupport wfTaskLifecycleSupport;
    private final WfFlowableVariableSupport variableSupport;

    public WfFlowableTaskMirror(TaskService taskService, WfTaskMapper wfTaskMapper,
                                WfTaskLifecycleSupport wfTaskLifecycleSupport, WfFlowableVariableSupport variableSupport) {
        this.taskService = taskService;
        this.wfTaskMapper = wfTaskMapper;
        this.wfTaskLifecycleSupport = wfTaskLifecycleSupport;
        this.variableSupport = variableSupport;
    }

    public void syncOpenTasks(WfInstance instance, String defKey, Date now, String createBy) {
        if (instance == null || StringUtils.isEmpty(instance.getEngineInstanceId())) {
            return;
        }
        List<Task> flowableTasks = taskService.createTaskQuery()
                .processInstanceId(instance.getEngineInstanceId())
                .active()
                .list();
        Set<String> activeEngineTaskIds = new HashSet<>();
        for (Task flowableTask : flowableTasks) {
            activeEngineTaskIds.add(flowableTask.getId());
            mirrorOne(instance, defKey, flowableTask, now, createBy);
        }
        List<WfTask> pendingTasks = wfTaskMapper.selectPendingByInstanceId(instance.getInstanceId());
        if (pendingTasks != null) {
            for (WfTask pending : pendingTasks) {
                if (StringUtils.isNotEmpty(pending.getEngineTaskId())
                        && !activeEngineTaskIds.contains(pending.getEngineTaskId())) {
                    // 条件更新，避免与用户完成操作并发时覆盖已批准状态
                    wfTaskMapper.cancelPendingByEngineTaskIdIfPending(pending.getEngineTaskId(), createBy, now);
                }
            }
        }
    }

    private void mirrorOne(WfInstance instance, String defKey, Task flowableTask, Date now, String createBy) {
        WfTask existing = wfTaskMapper.selectPendingByEngineTaskId(flowableTask.getId());
        Long assigneeUserId = variableSupport.parseAssigneeUserId(flowableTask.getAssignee());
        if (assigneeUserId == null) {
            // 无经办人的 BPMN 任务（candidateUsers/candidateGroups 建模）不能回退成发起人，
            // 否则会把待办错误地派给发起人造成越权，直接 fail-fast 暴露不支持建模。
            throw new ServiceException("BPMN task has no assignee (candidate user/group modeling is not supported): "
                    + flowableTask.getId() + ", node=" + flowableTask.getTaskDefinitionKey());
        }
        assigneeUserId = wfTaskLifecycleSupport.resolveDelegatedAssignee(assigneeUserId, defKey, now);
        if (existing != null) {
            if (!assigneeUserId.equals(existing.getAssigneeUserId())) {
                existing.setAssigneeUserId(assigneeUserId);
                existing.setUpdateBy(createBy);
                existing.setUpdateTime(now);
                wfTaskMapper.updateWfTask(existing);
            }
            return;
        }
        WfTask task = new WfTask();
        task.setInstanceId(instance.getInstanceId());
        task.setEngineTaskId(flowableTask.getId());
        task.setNodeId(flowableTask.getTaskDefinitionKey());
        task.setNodeName(flowableTask.getName());
        task.setAssigneeUserId(assigneeUserId);
        task.setStatus(WfConstants.TASK_PENDING);
        task.setTaskType(WfConstants.TASK_TYPE_NORMAL);
        task.setCreateBy(createBy);
        task.setCreateTime(now);
        try {
            wfTaskMapper.insertWfTask(task);
        } catch (DuplicateKeyException e) {
            // 并发 syncOpenTasks 可能重复镜像同一 engineTaskId，属可接受的幂等冲突
            log.debug("Concurrent mirror insert ignored, engineTaskId={}", flowableTask.getId());
        }
    }
}
