package com.ruoyi.workflow.service.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.dao.DuplicateKeyException;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.WfInstance;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfAddSignTaskDTO;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.domain.dto.WfReturnNodeDTO;
import com.ruoyi.workflow.domain.dto.WfReturnTaskDTO;
import com.ruoyi.workflow.domain.dto.WfTransferTaskDTO;
import com.ruoyi.workflow.engine.WfEngineTypes;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfGraphEngine;
import com.ruoyi.workflow.engine.WfNodeSpec;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.support.WfAssigneeResolver;
import com.ruoyi.workflow.service.support.WfDefinitionCache;
import com.ruoyi.workflow.service.support.WfInstanceLifecycleSupport;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * JSON linear graph process engine.
 */
@Component
public class WfLinearProcessEngine implements WfProcessEngine {

    @Autowired
    private WfDefinitionCache wfDefinitionCache;
    @Autowired
    private WfInstanceMapper wfInstanceMapper;
    @Autowired
    private WfTaskMapper wfTaskMapper;
    @Autowired
    private WfAssigneeResolver wfAssigneeResolver;
    @Autowired
    private WfTaskLifecycleSupport wfTaskLifecycleSupport;
    @Autowired
    private WfInstanceLifecycleSupport wfInstanceLifecycleSupport;

    @Override
    public boolean supportsDefinition(WfDefinition definition) {
        return definition != null && WfEngineTypes.isLinear(definition.getEngineType());
    }

    @Override
    public boolean supportsInstance(WfInstance instance) {
        return instance != null && WfEngineTypes.isLinear(instance.getEngineType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startProcess(WfDefinition definition, String businessType, String businessKey, String title,
                             String variablesJson, Long startUserId, String createBy) {
        if (definition == null) {
            throw new ServiceException("Process definition not found or disabled");
        }
        businessKey = StringUtils.trim(businessKey);
        if (StringUtils.isEmpty(businessKey)) {
            businessKey = "bk_" + IdUtils.fastSimpleUUID();
        }
        if (wfInstanceMapper.countRunningByBusiness(businessType, businessKey) > 0) {
            throw new ServiceException("A running instance already exists for this business key");
        }
        WfGraphDefinition graph = WfGraphEngine.parse(definition.getContent());
        String firstTaskNodeId = WfGraphEngine.firstUserTaskNodeId(graph);
        WfNodeSpec firstTask = WfGraphEngine.requireTaskNode(graph, firstTaskNodeId);
        List<Long> firstAssigneeIds = resolveNodeAssigneeUserIds(definition.getDefId(), startUserId, variablesJson,
                firstTaskNodeId, firstTask);
        if (firstAssigneeIds.isEmpty()) {
            throw new ServiceException("First task node must set assigneeUserId or choose approver when starting");
        }

        WfInstance instance = new WfInstance();
        instance.setDefId(definition.getDefId());
        instance.setDefKey(definition.getDefKey());
        instance.setEngineType(WfConstants.ENGINE_LINEAR);
        instance.setBusinessType(businessType);
        instance.setBusinessKey(businessKey);
        instance.setTitle(title);
        instance.setStatus(WfConstants.INSTANCE_RUNNING);
        instance.setStartUserId(startUserId);
        instance.setVariablesJson(variablesJson);
        instance.setCurrentNodeId(firstTaskNodeId);
        instance.setCurrentNodeName(firstTask.getName());
        instance.setCreateBy(createBy);
        Date now = DateUtils.getNowDate();
        instance.setCreateTime(now);
        insertInstanceGuarded(instance);
        createPendingTasksWithCc(instance.getInstanceId(), firstTaskNodeId, firstTask.getName(), firstAssigneeIds,
                definition.getDefKey(), variablesJson, now, createBy);

        return instance.getInstanceId();
    }

    /**
     * 依赖 wf_instance.uk_business(business_type, business_key) 唯一键互斥并发启动。
     */
    private void insertInstanceGuarded(WfInstance instance) {
        try {
            wfInstanceMapper.insertWfInstance(instance);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("A running instance already exists for this business key");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(WfCompleteTaskDTO dto, Long userId, String username) {
        if (dto.getTaskId() == null) {
            throw new ServiceException("taskId is required");
        }
        WfTask task = wfTaskMapper.selectWfTaskById(dto.getTaskId());
        if (task == null) {
            WfTask hist = wfTaskMapper.selectHistoricWfTaskById(dto.getTaskId());
            if (duplicateCompleteAllowsReturn(dto, hist, userId)) {
                return;
            }
            throw new ServiceException("Task not found");
        }
        if (!userId.equals(task.getAssigneeUserId())) {
            throw new ServiceException("No permission to complete this task");
        }
        if (!WfConstants.TASK_PENDING.equals(task.getStatus())) {
            if (duplicateCompleteAllowsReturn(dto, task, userId)) {
                return;
            }
            throw new ServiceException("Task already completed");
        }
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(task.getInstanceId());
        if (instance == null || !WfConstants.INSTANCE_RUNNING.equals(instance.getStatus())) {
            throw new ServiceException("Invalid process instance state");
        }
        WfGraphDefinition graph = wfDefinitionCache.getGraph(instance.getDefId());
        if (graph == null) {
            throw new ServiceException("Process definition missing");
        }
        Date now = DateUtils.getNowDate();
        String comment = StringUtils.substring(StringUtils.trim(dto.getComment()), 0, WfConstants.MAX_COMMENT_LENGTH);
        if (!dto.isApproved() && StringUtils.isEmpty(comment)) {
            throw new ServiceException("Reject comment is required");
        }

        if (!dto.isApproved()) {
            int casReject = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), userId, WfConstants.TASK_REJECTED,
                    comment == null ? "" : comment, username, now);
            if (casReject == 0) {
                if (duplicateCompleteAllowsReturnFromAny(dto, task.getTaskId(), userId)) {
                    return;
                }
                handleCompleteTaskCasLostRace(task.getTaskId(), userId);
            }
            finishTerminalInstance(instance, task.getNodeId(), task.getNodeName(), WfConstants.INSTANCE_REJECTED, now,
                    username);
            return;
        }

        int casApprove = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), userId, WfConstants.TASK_APPROVED,
                comment == null ? "" : comment, username, now);
        if (casApprove == 0) {
            if (duplicateCompleteAllowsReturnFromAny(dto, task.getTaskId(), userId)) {
                return;
            }
            handleCompleteTaskCasLostRace(task.getTaskId(), userId);
        }

        // 锁定实例行，串行化会签"最后完成者"判定，避免两个并发完成各自看到 restPending>0 而双双等待
        wfInstanceMapper.lockWfInstanceById(instance.getInstanceId());
        WfNodeSpec currentTaskSpec = WfGraphEngine.requireTaskNode(graph, task.getNodeId());
        int restPending = wfTaskMapper.countPendingByInstanceAndNode(instance.getInstanceId(), task.getNodeId());
        if (restPending > 0 && wfTaskLifecycleSupport.isAllSignMode(currentTaskSpec)) {
            return;
        }
        if (restPending > 0) {
            wfTaskMapper.cancelPendingByInstanceAndNode(instance.getInstanceId(), task.getNodeId(), username);
        }

        String nextNodeId = WfGraphEngine.nextNodeIdAfterTask(graph, task.getNodeId());
        if (StringUtils.isEmpty(nextNodeId)) {
            throw new ServiceException("Graph has no next node after task");
        }
        if (WfGraphEngine.isEndNode(graph, nextNodeId)) {
            finishTerminalInstance(instance, task.getNodeId(), task.getNodeName(), WfConstants.INSTANCE_APPROVED, now,
                    username);
            return;
        }

        WfNodeSpec nextTask = WfGraphEngine.requireTaskNode(graph, nextNodeId);
        List<Long> nextAssigneeIds = resolveNodeAssigneeUserIds(instance.getDefId(), instance.getStartUserId(),
                instance.getVariablesJson(), nextNodeId, nextTask);

        if (nextAssigneeIds.isEmpty()) {
            throw new ServiceException("Task node has no assigneeUserId: " + nextNodeId);
        }
        moveInstanceToNode(instance, nextNodeId, nextTask.getName(), now, username);
        createPendingTasksWithCc(instance.getInstanceId(), nextNodeId, nextTask.getName(), nextAssigneeIds,
                instance.getDefKey(), instance.getVariablesJson(), now, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferTask(WfTransferTaskDTO dto, Long userId, String username) {
        if (dto.getTaskId() == null || dto.getTargetUserId() == null) {
            throw new ServiceException("taskId and targetUserId are required");
        }
        String comment = StringUtils.trim(dto.getComment());
        if (StringUtils.isEmpty(comment)) {
            throw new ServiceException("Transfer comment is required");
        }
        if (dto.getTargetUserId().equals(userId)) {
            throw new ServiceException("Cannot transfer task to self");
        }
        WfTask task = wfTaskMapper.selectWfTaskById(dto.getTaskId());
        if (task == null) {
            throw new ServiceException("Task not found");
        }
        if (!WfConstants.TASK_PENDING.equals(task.getStatus())) {
            throw new ServiceException("Only pending task can be transferred");
        }
        if (!userId.equals(task.getAssigneeUserId())) {
            throw new ServiceException("Only current assignee can transfer task");
        }

        Date now = DateUtils.getNowDate();
        Long actualTargetUserId = wfTaskLifecycleSupport.resolveDelegatedAssignee(dto.getTargetUserId(), task.getDefKey(), now);
        if (actualTargetUserId.equals(task.getAssigneeUserId())) {
            throw new ServiceException("Target user resolves to current assignee");
        }
        String transferComment = "[transfer to user#" + dto.getTargetUserId() + "] " + comment;
        String newComment = StringUtils.substring(StringUtils.isNotEmpty(task.getComment())
                ? task.getComment() + "\n" + transferComment
                : transferComment, 0, WfConstants.MAX_COMMENT_LENGTH);
        int casTransfer = wfTaskMapper.updateWfTaskTransferIfPending(task.getTaskId(), task.getAssigneeUserId(),
                actualTargetUserId, WfConstants.TASK_TYPE_TRANSFER, userId, newComment, username, now);
        if (casTransfer == 0) {
            throw new ServiceException("Task state changed, please refresh and retry");
        }
        wfTaskLifecycleSupport.recordTaskOperation(task.getTaskId(), WfConstants.TASK_OP_TRANSFER, userId, dto.getTargetUserId(), comment,
                now);
        if (!actualTargetUserId.equals(dto.getTargetUserId())) {
            wfTaskLifecycleSupport.recordTaskOperation(task.getTaskId(), WfConstants.TASK_OP_DELEGATE_ASSIGN, dto.getTargetUserId(),
                    actualTargetUserId,
                    "委托代办: user#" + dto.getTargetUserId() + " -> user#" + actualTargetUserId, now);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnTask(WfReturnTaskDTO dto, Long userId, String username) {
        WfTask task = requirePendingTaskForAssignee(dto.getTaskId(), userId, "Only current assignee can return task");
        String targetNodeId = dto.getTargetNodeId() == null ? "" : dto.getTargetNodeId().trim();
        if (StringUtils.isEmpty(targetNodeId)) {
            throw new ServiceException("targetNodeId is required");
        }

        WfInstance instance = wfInstanceMapper.selectWfInstanceById(task.getInstanceId());
        if (instance == null || !WfConstants.INSTANCE_RUNNING.equals(instance.getStatus())) {
            throw new ServiceException("Invalid process instance state");
        }
        WfGraphDefinition graph = wfDefinitionCache.getGraph(instance.getDefId());
        if (graph == null) {
            throw new ServiceException("Process definition missing");
        }
        WfNodeSpec targetNode = WfGraphEngine.requireTaskNode(graph, targetNodeId);
        String comment = StringUtils.substring(StringUtils.trim(dto.getComment()), 0, WfConstants.MAX_COMMENT_LENGTH);
        if (StringUtils.isEmpty(comment)) {
            throw new ServiceException("Return comment is required");
        }

        wfTaskLifecycleSupport.ensureReturnTargetBeforeCurrent(graph, targetNodeId, task.getNodeId());

        Date now = DateUtils.getNowDate();
        int casReturn = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), userId, WfConstants.TASK_RETURNED,
                comment, username, now);
        if (casReturn == 0) {
            throw new ServiceException("Task state changed, please refresh and retry");
        }

        wfTaskMapper.cancelPendingByInstanceAndNode(instance.getInstanceId(), task.getNodeId(), username);

        List<Long> targetAssignees = resolveNodeAssigneeUserIds(instance.getDefId(), instance.getStartUserId(),
                instance.getVariablesJson(), targetNodeId, targetNode);

        if (targetAssignees.isEmpty()) {
            throw new ServiceException("Return target has no assigneeUserId: " + targetNodeId);
        }

        moveInstanceToNode(instance, targetNodeId, targetNode.getName(), now, username);

        List<WfTask> recheckTasks = wfTaskLifecycleSupport.createPendingTasksForNode(instance.getInstanceId(), targetNodeId,
                targetNode.getName(), targetAssignees, instance.getDefKey(), now, username,
                WfConstants.TASK_TYPE_RECHECK, task.getTaskId());
        for (WfTask recheckTask : recheckTasks) {
            Long toUser = recheckTask.getOriginalAssignee() != null ? recheckTask.getOriginalAssignee()
                    : recheckTask.getAssigneeUserId();
            wfTaskLifecycleSupport.recordTaskOperation(recheckTask.getTaskId(), WfConstants.TASK_OP_REJECT_BACK, userId, toUser, comment,
                    now);
        }
        wfInstanceLifecycleSupport.createNodeCcRecords(instance.getInstanceId(), targetNodeId, instance.getVariablesJson(), now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSignTask(WfAddSignTaskDTO dto, Long userId, String username) {
        WfTask task = requirePendingTaskForAssignee(dto.getTaskId(), userId, "Only current assignee can add sign");
        if (dto.getTargetUserId() == null) {
            throw new ServiceException("targetUserId is required");
        }
        String comment = StringUtils.substring(StringUtils.trim(dto.getComment()), 0, WfConstants.MAX_COMMENT_LENGTH);
        if (StringUtils.isEmpty(comment)) {
            throw new ServiceException("Add-sign comment is required");
        }
        Date now = DateUtils.getNowDate();
        Long actualTargetUserId = wfTaskLifecycleSupport.resolveDelegatedAssignee(dto.getTargetUserId(), task.getDefKey(), now);
        if (dto.getTargetUserId().equals(task.getAssigneeUserId())
                || actualTargetUserId.equals(task.getAssigneeUserId())) {
            throw new ServiceException("Cannot add sign to current assignee");
        }

        // 锁定实例行，串行化并发加签的重复检查
        wfInstanceMapper.lockWfInstanceById(task.getInstanceId());
        int exists = wfTaskMapper.countPendingByInstanceNodeAndAssignee(task.getInstanceId(), task.getNodeId(),
                actualTargetUserId);
        if (exists > 0) {
            throw new ServiceException("Target user already has pending task on this node");
        }
        if (!actualTargetUserId.equals(dto.getTargetUserId())) {
            int delegatorExists = wfTaskMapper.countPendingByInstanceNodeAndAssignee(task.getInstanceId(),
                    task.getNodeId(), dto.getTargetUserId());
            if (delegatorExists > 0) {
                throw new ServiceException("Target user already has pending task on this node");
            }
        }

        WfTask signTask = new WfTask();
        signTask.setInstanceId(task.getInstanceId());
        signTask.setNodeId(task.getNodeId());
        signTask.setNodeName(task.getNodeName());
        signTask.setAssigneeUserId(actualTargetUserId);
        signTask.setStatus(WfConstants.TASK_PENDING);
        signTask.setTaskType(WfConstants.TASK_TYPE_ADD_SIGN);
        signTask.setParentTaskId(task.getTaskId());
        if (!actualTargetUserId.equals(dto.getTargetUserId())) {
            signTask.setOriginalAssignee(dto.getTargetUserId());
        }
        signTask.setCreateBy(username);
        signTask.setCreateTime(now);
        wfTaskMapper.insertWfTask(signTask);

        signTask.setComment(StringUtils.substring("[add-sign] " + comment, 0, WfConstants.MAX_COMMENT_LENGTH));
        signTask.setUpdateBy(username);
        signTask.setUpdateTime(now);
        wfTaskMapper.updateWfTask(signTask);
        wfTaskLifecycleSupport.recordTaskOperation(signTask.getTaskId(), WfConstants.TASK_OP_ADD_SIGN, userId,
                dto.getTargetUserId(), comment, now);
        if (!actualTargetUserId.equals(dto.getTargetUserId())) {
            wfTaskLifecycleSupport.recordTaskOperation(signTask.getTaskId(), WfConstants.TASK_OP_DELEGATE_ASSIGN,
                    dto.getTargetUserId(), actualTargetUserId,
                    "委托代办: user#" + dto.getTargetUserId() + " -> user#" + actualTargetUserId, now);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInstance(WfInstance instance, String username, String reason) {
        if (instance == null || instance.getInstanceId() == null) {
            throw new ServiceException("Instance not found");
        }
        finishTerminalInstance(instance, instance.getCurrentNodeId(), instance.getCurrentNodeName(),
                WfConstants.INSTANCE_CANCELLED, DateUtils.getNowDate(), username);
    }

    @Override
    public List<WfReturnNodeDTO> listReturnableNodes(Long taskId, Long userId) {
        WfTask task = requirePendingTaskForAssignee(taskId, userId, "Only current assignee can query return nodes");
        WfInstance inst = wfInstanceMapper.selectWfInstanceById(task.getInstanceId());
        if (inst == null) {
            throw new ServiceException("Instance not found");
        }
        WfGraphDefinition retGraph = wfDefinitionCache.getGraph(inst.getDefId());
        if (retGraph == null) {
            throw new ServiceException("Process definition missing");
        }
        Map<String, Integer> graphNodeOrder = wfTaskLifecycleSupport.taskNodeOrder(retGraph);
        Integer currentOrder = graphNodeOrder.get(task.getNodeId());
        List<WfTask> history = wfTaskMapper.selectInstanceTaskHistory(task.getInstanceId());
        LinkedHashMap<String, String> candidates = new LinkedHashMap<>();
        if (history != null) {
            for (WfTask h : history) {
                if (h == null || h.getTaskId() == null || h.getTaskId() >= task.getTaskId()) {
                    continue;
                }
                if (!WfConstants.TASK_APPROVED.equals(h.getStatus()) && !WfConstants.TASK_RETURNED.equals(h.getStatus())) {
                    continue;
                }
                if (StringUtils.isEmpty(h.getNodeId()) || h.getNodeId().equals(task.getNodeId())) {
                    continue;
                }
                if (currentOrder != null) {
                    Integer ho = graphNodeOrder.get(h.getNodeId());
                    if (ho == null || ho >= currentOrder) {
                        continue;
                    }
                }
                candidates.put(h.getNodeId(), h.getNodeName());
            }
        }

        List<WfReturnNodeDTO> out = new ArrayList<>();
        List<Map.Entry<String, String>> entries = new ArrayList<>(candidates.entrySet());
        Collections.reverse(entries);
        for (Map.Entry<String, String> e : entries) {
            out.add(new WfReturnNodeDTO(e.getKey(), e.getValue()));
        }
        return out;
    }

    private WfTask requirePendingTaskForAssignee(Long taskId, Long userId, String noPermMsg) {
        if (taskId == null) {
            throw new ServiceException("taskId is required");
        }
        WfTask task = wfTaskMapper.selectWfTaskById(taskId);
        if (task == null) {
            throw new ServiceException("Task not found");
        }
        if (!WfConstants.TASK_PENDING.equals(task.getStatus())) {
            throw new ServiceException("Task already completed");
        }
        if (!userId.equals(task.getAssigneeUserId())) {
            throw new ServiceException(noPermMsg);
        }
        return task;
    }

    private List<Long> resolveNodeAssigneeUserIds(Long defId, Long startUserId, String variablesJson, String nodeId,
                                                  WfNodeSpec taskNode) {
        return wfAssigneeResolver.resolveAssigneeUserIds(defId, startUserId, variablesJson, nodeId,
                taskNode.getAssigneeUserId(), taskNode.getAssigneeUserIds());
    }

    private void createPendingTasksWithCc(Long instanceId, String nodeId, String nodeName, List<Long> assigneeIds,
                                          String defKey, String variablesJson, Date now, String username) {
        wfTaskLifecycleSupport.createPendingTasksForNode(instanceId, nodeId, nodeName, assigneeIds, defKey, now,
                username);
        wfInstanceLifecycleSupport.createNodeCcRecords(instanceId, nodeId, variablesJson, now);
    }

    private void moveInstanceToNode(WfInstance instance, String nodeId, String nodeName, Date now, String username) {
        instance.setCurrentNodeId(nodeId);
        instance.setCurrentNodeName(nodeName);
        instance.setUpdateBy(username);
        instance.setUpdateTime(now);
        wfInstanceMapper.updateWfInstance(instance);
    }

    private void finishTerminalInstance(WfInstance instance, String currentNodeId, String currentNodeName,
                                        String instanceStatus, Date now, String username) {
        wfTaskMapper.cancelPendingByInstanceAndNode(instance.getInstanceId(), currentNodeId, username);
        instance.setStatus(instanceStatus);
        instance.setCurrentNodeId(currentNodeId);
        instance.setCurrentNodeName(currentNodeName);
        instance.setUpdateBy(username);
        instance.setUpdateTime(now);
        wfInstanceMapper.updateWfInstance(instance);
        wfTaskMapper.cancelPendingByInstanceId(instance.getInstanceId(), username);
        wfInstanceLifecycleSupport.createEndCcRecords(instance.getInstanceId(), instance.getVariablesJson(), now);
        wfInstanceLifecycleSupport.archiveAndClearTerminalInstance(instance);
    }

    private boolean duplicateCompleteAllowsReturn(WfCompleteTaskDTO dto, WfTask snap, Long userId) {
        return wfTaskLifecycleSupport.duplicateCompleteAllowsReturn(dto, snap, userId);
    }

    private boolean duplicateCompleteAllowsReturnFromAny(WfCompleteTaskDTO dto, Long taskId, Long userId) {
        WfTask r = wfTaskMapper.selectWfTaskById(taskId);
        if (duplicateCompleteAllowsReturn(dto, r, userId)) {
            return true;
        }
        WfTask h = wfTaskMapper.selectHistoricWfTaskById(taskId);
        return duplicateCompleteAllowsReturn(dto, h, userId);
    }

    private void handleCompleteTaskCasLostRace(Long taskId, Long userId) {
        WfTask r = wfTaskMapper.selectWfTaskById(taskId);
        if (r != null && WfConstants.TASK_PENDING.equals(r.getStatus())) {
            throw new ServiceException("Concurrent task update, please retry");
        }
        throw new ServiceException("Task already completed");
    }
}
