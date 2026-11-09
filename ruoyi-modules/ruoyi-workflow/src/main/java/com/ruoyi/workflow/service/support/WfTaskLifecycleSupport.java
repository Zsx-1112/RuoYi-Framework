
package com.ruoyi.workflow.service.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfTask;
import com.ruoyi.workflow.domain.dto.WfCompleteTaskDTO;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfNodeSpec;
import com.ruoyi.workflow.mapper.WfTaskMapper;

/**
 * 流程任务生命周期协作类
 *
 * @author ruoyi
 * @since 2026-05-26
 */
@Component
public class WfTaskLifecycleSupport {

    private final WfTaskMapper wfTaskMapper;

    public WfTaskLifecycleSupport(WfTaskMapper wfTaskMapper) {
        this.wfTaskMapper = wfTaskMapper;
    }

    public List<WfTask> createPendingTasksForNode(Long instanceId, String nodeId, String nodeName,
                                                  List<Long> assigneeIds, String defKey, Date now, String createBy) {
        return createPendingTasksForNode(instanceId, nodeId, nodeName, assigneeIds, defKey, now, createBy,
                WfConstants.TASK_TYPE_NORMAL, null);
    }

    public List<WfTask> createPendingTasksForNode(Long instanceId, String nodeId, String nodeName,
                                                  List<Long> assigneeIds, String defKey, Date now, String createBy, String taskType, Long parentTaskId) {
        if (assigneeIds == null || assigneeIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<WfTask> createdTasks = new ArrayList<>();
        String normalizedTaskType = StringUtils.isEmpty(taskType) ? WfConstants.TASK_TYPE_NORMAL : taskType;
        for (Long uid : assigneeIds) {
            if (uid == null) {
                continue;
            }
            Long actualAssignee = resolveDelegatedAssignee(uid, defKey, now);
            WfTask task = new WfTask();
            task.setInstanceId(instanceId);
            task.setNodeId(nodeId);
            task.setNodeName(nodeName);
            task.setAssigneeUserId(actualAssignee);
            task.setStatus(WfConstants.TASK_PENDING);
            task.setTaskType(normalizedTaskType);
            task.setParentTaskId(parentTaskId);
            if (!actualAssignee.equals(uid)) {
                task.setOriginalAssignee(uid);
            }
            task.setCreateBy(createBy);
            task.setCreateTime(now);
            wfTaskMapper.insertWfTask(task);
            if (!actualAssignee.equals(uid)) {
                recordTaskOperation(task.getTaskId(), WfConstants.TASK_OP_DELEGATE_ASSIGN, uid, actualAssignee,
                        "委托代办: user#" + uid + " -> user#" + actualAssignee, now);
            }
            createdTasks.add(task);
        }
        return createdTasks;
    }

    public Long resolveDelegatedAssignee(Long assigneeUserId, String defKey, Date now) {
        if (assigneeUserId == null) {
            return null;
        }
        Long delegateUserId = wfTaskMapper.selectActiveDelegateUserId(assigneeUserId, defKey, now);
        if (delegateUserId == null || delegateUserId.equals(assigneeUserId)) {
            return assigneeUserId;
        }
        return delegateUserId;
    }

    public void recordTaskOperation(Long taskId, String operation, Long fromUser, Long toUser, String comment,
                                    Date createTime) {
        if (taskId == null || StringUtils.isEmpty(operation)) {
            return;
        }
        String normalizedComment = StringUtils.substring(StringUtils.trimToEmpty(comment), 0, 500);
        wfTaskMapper.insertTaskExt(taskId, operation, fromUser, toUser, normalizedComment, createTime);
    }

    public void ensureReturnTargetBeforeCurrent(WfGraphDefinition graph, String targetNodeId, String currentNodeId) {
        Map<String, Integer> orderMap = taskNodeOrder(graph);
        Integer targetOrder = orderMap.get(targetNodeId);
        Integer currentOrder = orderMap.get(currentNodeId);
        if (targetOrder == null || currentOrder == null) {
            throw new ServiceException("Invalid return target node");
        }
        if (targetOrder >= currentOrder) {
            throw new ServiceException("Return target must be an earlier node");
        }
    }

    public Map<String, Integer> taskNodeOrder(WfGraphDefinition graph) {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        String nodeId = graph.getStartNode();
        int guard = 0;
        int taskOrder = 0;
        while (nodeId != null && guard++ < 512) {
            WfNodeSpec node = graph.getNodes().get(nodeId);
            if (node == null) {
                break;
            }
            if ("task".equalsIgnoreCase(node.getType())) {
                map.put(nodeId, ++taskOrder);
            }
            if ("end".equalsIgnoreCase(node.getType())) {
                break;
            }
            nodeId = node.getNext();
        }
        return map;
    }

    public boolean isAllSignMode(WfNodeSpec node) {
        if (node == null) {
            return true;
        }
        String signType = node.getSignType();
        if (StringUtils.isEmpty(signType)) {
            return true;
        }
        return !"any".equalsIgnoreCase(signType.trim());
    }

    /**
     * 重复完成重放判定：同一经办人对同一任务的同方向重复提交视为幂等成功。
     * LINEAR 与 BPMN 引擎共用，保证双轨语义一致。
     */
    public boolean duplicateCompleteAllowsReturn(WfCompleteTaskDTO dto, WfTask snap, Long userId) {
        if (snap == null) {
            return false;
        }
        if (!userId.equals(snap.getAssigneeUserId())) {
            return false;
        }
        if (dto.isApproved()) {
            return WfConstants.TASK_APPROVED.equals(snap.getStatus());
        }
        return WfConstants.TASK_REJECTED.equals(snap.getStatus());
    }
}

