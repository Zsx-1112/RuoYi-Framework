package com.ruoyi.workflow.service.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.uuid.IdUtils;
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
import com.ruoyi.workflow.engine.WfNodeSpec;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableBpmnSupport;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableDefinitionSupport;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableTaskMirror;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableVariableSupport;
import com.ruoyi.workflow.service.support.WfAssigneeResolver;
import com.ruoyi.workflow.service.support.WfDefinitionCache;
import com.ruoyi.workflow.service.support.WfInstanceLifecycleSupport;
import com.ruoyi.workflow.service.support.WfTaskLifecycleSupport;

/**
 * Flowable BPMN process engine with wf_task / wf_instance facade mirroring.
 */
@Component
public class WfFlowableProcessEngine implements WfProcessEngine {

    private static final Logger log = LoggerFactory.getLogger(WfFlowableProcessEngine.class);

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final WfDefinitionCache wfDefinitionCache;
    private final WfInstanceMapper wfInstanceMapper;
    private final WfTaskMapper wfTaskMapper;
    private final WfAssigneeResolver wfAssigneeResolver;
    private final WfTaskLifecycleSupport wfTaskLifecycleSupport;
    private final WfInstanceLifecycleSupport wfInstanceLifecycleSupport;
    private final WfFlowableDefinitionSupport definitionSupport;
    private final WfFlowableTaskMirror taskMirror;
    private final WfFlowableVariableSupport variableSupport;

    public WfFlowableProcessEngine(RuntimeService runtimeService, TaskService taskService,
                                   WfDefinitionCache wfDefinitionCache, WfInstanceMapper wfInstanceMapper, WfTaskMapper wfTaskMapper,
                                   WfAssigneeResolver wfAssigneeResolver, WfTaskLifecycleSupport wfTaskLifecycleSupport,
                                   WfInstanceLifecycleSupport wfInstanceLifecycleSupport, WfFlowableDefinitionSupport definitionSupport,
                                   WfFlowableTaskMirror taskMirror, WfFlowableVariableSupport variableSupport) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.wfDefinitionCache = wfDefinitionCache;
        this.wfInstanceMapper = wfInstanceMapper;
        this.wfTaskMapper = wfTaskMapper;
        this.wfAssigneeResolver = wfAssigneeResolver;
        this.wfTaskLifecycleSupport = wfTaskLifecycleSupport;
        this.wfInstanceLifecycleSupport = wfInstanceLifecycleSupport;
        this.definitionSupport = definitionSupport;
        this.taskMirror = taskMirror;
        this.variableSupport = variableSupport;
    }

    @Override
    public boolean supportsDefinition(WfDefinition definition) {
        return definition != null && WfEngineTypes.isBpmn(definition.getEngineType());
    }

    @Override
    public boolean supportsInstance(WfInstance instance) {
        return instance != null && WfEngineTypes.isBpmn(instance.getEngineType());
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
        definitionSupport.ensureDeployed(definition);
        String firstTaskNodeId = WfFlowableBpmnSupport.firstUserTaskId(definition.getContent());
        List<Long> assigneeIds = wfAssigneeResolver.resolveAssigneeUserIds(definition.getDefId(), startUserId,
                variablesJson, firstTaskNodeId, null, null);
        if (assigneeIds.isEmpty()) {
            throw new ServiceException("First task node must set assigneeUserId or choose approver when starting");
        }

        Map<String, Object> variables = variableSupport.toProcessVariables(variablesJson);
        if (assigneeIds.size() > 1) {
            // BPMN 首节点为单经办人建模（flowable:assignee），多审批人时仅第一人生效，与 LINEAR 轨道行为不同
            log.warn("BPMN definition {} first node got {} assignees; only the first one ({}) takes effect",
                    definition.getDefKey(), assigneeIds.size(), assigneeIds.get(0));
        }
        variables.put("assigneeUserId", String.valueOf(assigneeIds.get(0)));
        variables.put("approved", true);

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(definition.getDefKey(), businessKey,
                variables);

        WfInstance instance = new WfInstance();
        instance.setDefId(definition.getDefId());
        instance.setDefKey(definition.getDefKey());
        instance.setEngineType(WfConstants.ENGINE_BPMN);
        instance.setEngineInstanceId(processInstance.getId());
        instance.setBusinessType(businessType);
        instance.setBusinessKey(businessKey);
        instance.setTitle(title);
        instance.setStatus(WfConstants.INSTANCE_RUNNING);
        instance.setStartUserId(startUserId);
        instance.setVariablesJson(variablesJson);
        instance.setCurrentNodeId(firstTaskNodeId);
        instance.setCreateBy(createBy);
        Date now = DateUtils.getNowDate();
        instance.setCreateTime(now);
        return startProcessAfterInstanceInsert(definition, instance, variablesJson, now, createBy,
                businessType, businessKey);
    }

    private Long startProcessAfterInstanceInsert(WfDefinition definition, WfInstance instance, String variablesJson,
                                                 Date now, String createBy, String businessType,
                                                 String businessKey) {
        insertInstanceGuarded(instance);

        taskMirror.syncOpenTasks(instance, instance.getDefKey(), now, createBy);
        updateCurrentNodeFromPending(instance, now, createBy);
        wfInstanceLifecycleSupport.createNodeCcRecords(instance.getInstanceId(), instance.getCurrentNodeId(),
                variablesJson, now);
        return instance.getInstanceId();
    }

    /**
     * 依赖 wf_instance.uk_business(business_type, business_key) 唯一键互斥并发启动；
     * 冲突时抛出异常回滚整个事务（含已启动的 Flowable 运行时实例）。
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
        // 与 LINEAR 引擎对齐：同方向重复提交幂等返回
        WfTask task = wfTaskMapper.selectWfTaskById(dto.getTaskId());
        if (task == null) {
            WfTask hist = wfTaskMapper.selectHistoricWfTaskById(dto.getTaskId());
            if (wfTaskLifecycleSupport.duplicateCompleteAllowsReturn(dto, hist, userId)) {
                return;
            }
            throw new ServiceException("Task not found");
        }
        if (!WfConstants.TASK_PENDING.equals(task.getStatus())) {
            if (wfTaskLifecycleSupport.duplicateCompleteAllowsReturn(dto, task, userId)) {
                return;
            }
            throw new ServiceException("Task already completed");
        }
        if (!userId.equals(task.getAssigneeUserId())) {
            throw new ServiceException("No permission to complete this task");
        }
        WfInstance instance = requireRunningInstance(task.getInstanceId());
        Date now = DateUtils.getNowDate();
        String comment = StringUtils.substring(StringUtils.trim(dto.getComment()), 0, WfConstants.MAX_COMMENT_LENGTH);
        if (!dto.isApproved() && StringUtils.isEmpty(comment)) {
            throw new ServiceException("Reject comment is required");
        }

        if (!dto.isApproved()) {
            if (StringUtils.isEmpty(task.getEngineTaskId())) {
                finishAddSignReject(task, comment, username, now);
                return;
            }
            int casReject = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), userId,
                    WfConstants.TASK_REJECTED, comment == null ? "" : comment, username, now);
            if (casReject == 0) {
                throw new ServiceException("Task already completed");
            }
            runtimeService.deleteProcessInstance(instance.getEngineInstanceId(), comment);
            finishTerminalInstance(instance, task.getNodeId(), task.getNodeName(), WfConstants.INSTANCE_REJECTED, now,
                    username);
            return;
        }

        int casApprove = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), userId, WfConstants.TASK_APPROVED,
                comment == null ? "" : comment, username, now);
        if (casApprove == 0) {
            throw new ServiceException("Task already completed");
        }

        // 锁定实例行，串行化会签"最后完成者"判定
        wfInstanceMapper.lockWfInstanceById(instance.getInstanceId());
        int restPending = wfTaskMapper.countPendingByInstanceAndNode(instance.getInstanceId(), task.getNodeId());
        if (restPending > 0) {
            // 或签（signType=any，约定写在节点 documentation 中）：任一人完成即取消同节点其余待办并推进
            String bpmnContent = requireDefinitionContent(instance.getDefId());
            if (WfFlowableBpmnSupport.isAnySignNode(bpmnContent, task.getNodeId())) {
                wfTaskMapper.cancelPendingByInstanceAndNode(instance.getInstanceId(), task.getNodeId(), username);
            } else {
                return;
            }
        }

        String engineTaskId = resolveEngineTaskIdForNodeAdvance(instance, task);
        if (StringUtils.isEmpty(engineTaskId)) {
            throw new ServiceException("BPMN task mapping missing engineTaskId");
        }

        Map<String, Object> variables = variableSupport.toProcessVariables(instance.getVariablesJson());
        variables.put("approved", true);
        taskService.complete(engineTaskId, variables);

        ProcessInstance running = runtimeService.createProcessInstanceQuery()
                .processInstanceId(instance.getEngineInstanceId())
                .singleResult();
        if (running == null) {
            finishTerminalInstance(instance, task.getNodeId(), task.getNodeName(), WfConstants.INSTANCE_APPROVED, now,
                    username);
            return;
        }

        taskMirror.syncOpenTasks(instance, instance.getDefKey(), now, username);
        updateCurrentNodeFromPending(instance, now, username);
        if (StringUtils.isNotEmpty(instance.getCurrentNodeId())) {
            wfInstanceLifecycleSupport.createNodeCcRecords(instance.getInstanceId(), instance.getCurrentNodeId(),
                    instance.getVariablesJson(), now);
        }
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
        WfTask task = requirePendingTaskForAssignee(dto.getTaskId(), userId, "Only current assignee can transfer task");
        if (StringUtils.isEmpty(task.getEngineTaskId())) {
            throw new ServiceException("Add-sign task cannot be transferred");
        }

        Date now = DateUtils.getNowDate();
        Long actualTargetUserId = wfTaskLifecycleSupport.resolveDelegatedAssignee(dto.getTargetUserId(),
                task.getDefKey(), now);
        if (actualTargetUserId.equals(task.getAssigneeUserId())) {
            throw new ServiceException("Target user resolves to current assignee");
        }

        taskService.setAssignee(task.getEngineTaskId(), String.valueOf(actualTargetUserId));
        String transferComment = "[transfer to user#" + dto.getTargetUserId() + "] " + comment;
        String newComment = StringUtils.substring(StringUtils.isNotEmpty(task.getComment())
                ? task.getComment() + "\n" + transferComment
                : transferComment, 0, WfConstants.MAX_COMMENT_LENGTH);
        int casTransfer = wfTaskMapper.updateWfTaskTransferIfPending(task.getTaskId(), task.getAssigneeUserId(),
                actualTargetUserId, WfConstants.TASK_TYPE_TRANSFER, userId, newComment, username, now);
        if (casTransfer == 0) {
            // 抛出异常回滚整个事务，Flowable 侧 setAssignee 一并回滚
            throw new ServiceException("Task state changed, please refresh and retry");
        }
        wfTaskLifecycleSupport.recordTaskOperation(task.getTaskId(), WfConstants.TASK_OP_TRANSFER, userId,
                dto.getTargetUserId(), comment, now);
        recordDelegateAssignIfNeeded(task.getTaskId(), dto.getTargetUserId(), actualTargetUserId, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnTask(WfReturnTaskDTO dto, Long userId, String username) {
        WfTask task = requirePendingTaskForAssignee(dto.getTaskId(), userId, "Only current assignee can return task");
        if (StringUtils.isEmpty(task.getEngineTaskId())) {
            throw new ServiceException("Add-sign task cannot initiate return");
        }
        String targetNodeId = dto.getTargetNodeId() == null ? "" : dto.getTargetNodeId().trim();
        if (StringUtils.isEmpty(targetNodeId)) {
            throw new ServiceException("targetNodeId is required");
        }
        String comment = StringUtils.substring(StringUtils.trim(dto.getComment()), 0, WfConstants.MAX_COMMENT_LENGTH);
        if (StringUtils.isEmpty(comment)) {
            throw new ServiceException("Return comment is required");
        }

        WfInstance instance = requireRunningInstance(task.getInstanceId());
        String bpmnContent = requireDefinitionContent(instance.getDefId());
        WfFlowableBpmnSupport.ensureReturnTargetBeforeCurrent(bpmnContent, targetNodeId, task.getNodeId());

        Date now = DateUtils.getNowDate();
        int casReturn = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), userId, WfConstants.TASK_RETURNED,
                comment, username, now);
        if (casReturn == 0) {
            throw new ServiceException("Task state changed, please refresh and retry");
        }
        wfTaskMapper.cancelPendingByInstanceAndNode(instance.getInstanceId(), task.getNodeId(), username);

        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(instance.getEngineInstanceId())
                .moveActivityIdTo(task.getNodeId(), targetNodeId)
                .changeState();

        taskMirror.syncOpenTasks(instance, instance.getDefKey(), now, username);
        updateCurrentNodeFromPending(instance, now, username);
        wfInstanceLifecycleSupport.createNodeCcRecords(instance.getInstanceId(), targetNodeId,
                instance.getVariablesJson(), now);

        List<WfTask> pendingTasks = wfTaskMapper.selectPendingByInstanceId(instance.getInstanceId());
        if (pendingTasks != null) {
            for (WfTask pending : pendingTasks) {
                if (pending != null && targetNodeId.equals(pending.getNodeId())) {
                    wfTaskLifecycleSupport.recordTaskOperation(pending.getTaskId(), WfConstants.TASK_OP_REJECT_BACK,
                            userId, pending.getAssigneeUserId(), comment, now);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSignTask(WfAddSignTaskDTO dto, Long userId, String username) {
        WfTask task = requirePendingTaskForAssignee(dto.getTaskId(), userId, "Only current assignee can add sign");
        if (dto.getTargetUserId() == null) {
            throw new ServiceException("targetUserId is required");
        }
        if (StringUtils.isEmpty(task.getEngineTaskId())) {
            throw new ServiceException("Add-sign can only be created from primary BPMN task");
        }
        String comment = StringUtils.substring(StringUtils.trim(dto.getComment()), 0, WfConstants.MAX_COMMENT_LENGTH);
        if (StringUtils.isEmpty(comment)) {
            throw new ServiceException("Add-sign comment is required");
        }

        Date now = DateUtils.getNowDate();
        Long actualTargetUserId = wfTaskLifecycleSupport.resolveDelegatedAssignee(dto.getTargetUserId(),
                task.getDefKey(), now);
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
        recordDelegateAssignIfNeeded(signTask.getTaskId(), dto.getTargetUserId(), actualTargetUserId, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInstance(WfInstance instance, String username, String reason) {
        if (instance == null || instance.getInstanceId() == null) {
            throw new ServiceException("Instance not found");
        }
        if (StringUtils.isEmpty(instance.getEngineInstanceId())) {
            throw new ServiceException("BPMN instance missing engineInstanceId");
        }
        // 删除 Flowable 运行时，避免孤儿流程；与镜像归档同事务，回滚一致
        runtimeService.deleteProcessInstance(instance.getEngineInstanceId(), reason);
        finishTerminalInstance(instance, instance.getCurrentNodeId(), instance.getCurrentNodeName(),
                WfConstants.INSTANCE_CANCELLED, DateUtils.getNowDate(), username);
    }

    @Override
    public List<WfReturnNodeDTO> listReturnableNodes(Long taskId, Long userId) {
        WfTask task = requirePendingTaskForAssignee(taskId, userId, "Only current assignee can query return nodes");
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(task.getInstanceId());
        if (instance == null) {
            throw new ServiceException("Instance not found");
        }
        String bpmnContent = requireDefinitionContent(instance.getDefId());
        Map<String, Integer> nodeOrder = WfFlowableBpmnSupport.userTaskOrder(bpmnContent);
        Integer currentOrder = nodeOrder.get(task.getNodeId());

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
                    Integer historyOrder = nodeOrder.get(h.getNodeId());
                    if (historyOrder == null || historyOrder >= currentOrder) {
                        continue;
                    }
                }
                candidates.put(h.getNodeId(), h.getNodeName());
            }
        }

        List<WfReturnNodeDTO> out = new ArrayList<>();
        List<Map.Entry<String, String>> entries = new ArrayList<>(candidates.entrySet());
        Collections.reverse(entries);
        for (Map.Entry<String, String> entry : entries) {
            out.add(new WfReturnNodeDTO(entry.getKey(), entry.getValue()));
        }
        return out;
    }

    private void finishAddSignReject(WfTask task, String comment, String username, Date now) {
        int casReject = wfTaskMapper.updateWfTaskFinishIfPending(task.getTaskId(), task.getAssigneeUserId(),
                WfConstants.TASK_REJECTED, comment == null ? "" : comment, username, now);
        if (casReject == 0) {
            throw new ServiceException("Task already completed");
        }
        WfInstance instance = requireRunningInstance(task.getInstanceId());
        runtimeService.deleteProcessInstance(instance.getEngineInstanceId(), comment);
        finishTerminalInstance(instance, task.getNodeId(), task.getNodeName(), WfConstants.INSTANCE_REJECTED, now,
                username);
    }

    private String resolveEngineTaskIdForNodeAdvance(WfInstance instance, WfTask completedTask) {
        if (StringUtils.isNotEmpty(completedTask.getEngineTaskId())) {
            return completedTask.getEngineTaskId();
        }
        Task flowableTask = taskService.createTaskQuery()
                .processInstanceId(instance.getEngineInstanceId())
                .taskDefinitionKey(completedTask.getNodeId())
                .active()
                .singleResult();
        return flowableTask == null ? null : flowableTask.getId();
    }

    private String requireDefinitionContent(Long defId) {
        String content = wfDefinitionCache.getContent(defId);
        if (StringUtils.isEmpty(content)) {
            throw new ServiceException("Process definition missing");
        }
        return content;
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

    private void recordDelegateAssignIfNeeded(Long taskId, Long requestedUserId, Long actualUserId, Date now) {
        if (actualUserId.equals(requestedUserId)) {
            return;
        }
        wfTaskLifecycleSupport.recordTaskOperation(taskId, WfConstants.TASK_OP_DELEGATE_ASSIGN, requestedUserId,
                actualUserId, "delegate assign: user#" + requestedUserId + " -> user#" + actualUserId, now);
    }

    private void updateCurrentNodeFromPending(WfInstance instance, Date now, String username) {
        List<WfTask> pendingTasks = wfTaskMapper.selectPendingByInstanceId(instance.getInstanceId());
        if (pendingTasks == null || pendingTasks.isEmpty()) {
            instance.setCurrentNodeId(null);
            instance.setCurrentNodeName(null);
        } else {
            WfTask first = pendingTasks.get(0);
            instance.setCurrentNodeId(first.getNodeId());
            instance.setCurrentNodeName(first.getNodeName());
        }
        instance.setUpdateBy(username);
        instance.setUpdateTime(now);
        wfInstanceMapper.updateWfInstance(instance);
    }

    private WfInstance requireRunningInstance(Long instanceId) {
        WfInstance instance = wfInstanceMapper.selectWfInstanceById(instanceId);
        if (instance == null || !WfConstants.INSTANCE_RUNNING.equals(instance.getStatus())) {
            throw new ServiceException("Invalid process instance state");
        }
        return instance;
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
}
