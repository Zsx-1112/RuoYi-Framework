
package com.ruoyi.workflow.service.support;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.mapper.WfTaskMapper;
import com.ruoyi.workflow.utils.WfJsonUtils;
import com.ruoyi.workflow.utils.WfValueUtils;

/**
 * 流程节点审批人解析协作类
 *
 * @author ruoyi
 * @since 2026-05-26
 */
@Component
public class WfAssigneeResolver {
    private static final Logger log = LoggerFactory.getLogger(WfAssigneeResolver.class);

    private final WfTaskMapper wfTaskMapper;

    public WfAssigneeResolver(WfTaskMapper wfTaskMapper) {
        this.wfTaskMapper = wfTaskMapper;
    }

    public List<Long> resolveAssigneeUserIds(Long defId, Long startUserId, String variablesJson, String taskNodeId,
                                             Long graphAssignee, List<Long> graphAssignees) {
        List<Long> fromVariables = extractNodeApproverUserIds(variablesJson, taskNodeId);
        if (!fromVariables.isEmpty()) {
            List<Long> allowedFromConfig = extractConfigApproverUserIds(defId, taskNodeId, startUserId);
            if (!allowedFromConfig.isEmpty()) {
                Set<Long> allowed = new LinkedHashSet<>(normalizeLongList(allowedFromConfig));
                for (Long uid : fromVariables) {
                    if (uid != null && !allowed.contains(uid)) {
                        throw new ServiceException(
                                "Approver user " + uid + " is not in configured candidates for node " + taskNodeId);
                    }
                }
            }
            return fromVariables;
        }
        List<Long> fromConfig = extractConfigApproverUserIds(defId, taskNodeId, startUserId);
        if (!fromConfig.isEmpty()) {
            return fromConfig;
        }
        List<Long> fromGraphMulti = normalizeLongList(graphAssignees);
        if (!fromGraphMulti.isEmpty()) {
            return fromGraphMulti;
        }
        if (graphAssignee != null) {
            return Collections.singletonList(graphAssignee);
        }
        return Collections.emptyList();
    }

    List<Long> extractConfigApproverUserIds(Long defId, String taskNodeId, Long startUserId) {
        if (defId == null || StringUtils.isEmpty(taskNodeId)) {
            return Collections.emptyList();
        }
        // 不吞异常：DB 故障若被当成"无配置"，会静默走图定义兜底并把故障伪装成审批人错误
        List<Long> ids = wfTaskMapper.selectNodeAssigneeUserIds(defId, taskNodeId, startUserId);
        return normalizeLongList(ids);
    }

    @SuppressWarnings("unchecked")
    List<Long> extractNodeApproverUserIds(String variablesJson, String taskNodeId) {
        if (StringUtils.isEmpty(variablesJson) || StringUtils.isEmpty(taskNodeId)) {
            return Collections.emptyList();
        }
        try {
            Map<String, Object> root = WfJsonUtils.mapper().readValue(variablesJson,
                    new TypeReference<Map<String, Object>>() {
                    });
            Map<String, Object> approvers = null;
            Object camel = root.get("wfNodeApprovers");
            if (camel instanceof Map) {
                approvers = (Map<String, Object>) camel;
            }
            if (approvers == null) {
                Object snake = root.get("wf_node_approvers");
                if (snake instanceof Map) {
                    approvers = (Map<String, Object>) snake;
                }
            }
            if (approvers == null || approvers.isEmpty()) {
                return Collections.emptyList();
            }
            return WfValueUtils.objectToLongList(approvers.get(taskNodeId));
        } catch (Exception e) {
            log.warn("解析节点审批人变量失败 nodeId={}", taskNodeId, e);
            return Collections.emptyList();
        }
    }

    List<Long> normalizeLongList(Collection<Long> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> set = new LinkedHashSet<>();
        for (Long value : values) {
            if (value != null) {
                set.add(value);
            }
        }
        return new ArrayList<>(set);
    }

}

