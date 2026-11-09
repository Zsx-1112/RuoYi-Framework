package com.ruoyi.workflow.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.constants.WfConstants;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.dto.WfValidateGraphBody;
import com.ruoyi.workflow.engine.WfBpmnContentValidator;
import com.ruoyi.workflow.engine.WfEngineTypes;
import com.ruoyi.workflow.engine.WfGraphDefinition;
import com.ruoyi.workflow.engine.WfGraphEngine;
import com.ruoyi.workflow.mapper.WfDefinitionMapper;
import com.ruoyi.workflow.mapper.WfInstanceMapper;
import com.ruoyi.workflow.service.IWfDefinitionService;
import com.ruoyi.workflow.service.support.WfDefinitionCache;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableBpmnSupport;
import com.ruoyi.workflow.service.engine.flowable.WfFlowableDefinitionSupport;
import com.ruoyi.workflow.utils.WfJsonUtils;

/**
 * 流程定义
 *
 * @author ruoyi
 */
@Service
public class WfDefinitionServiceImpl implements IWfDefinitionService {

    @Autowired
    private WfDefinitionMapper wfDefinitionMapper;
    @Autowired
    private WfInstanceMapper wfInstanceMapper;
    @Autowired
    private WfFlowableDefinitionSupport wfFlowableDefinitionSupport;
    @Autowired
    private WfDefinitionCache wfDefinitionCache;

    @Override
    public WfDefinition selectWfDefinitionByDefId(Long defId) {
        return wfDefinitionMapper.selectWfDefinitionByDefId(defId);
    }

    @Override
    public List<WfDefinition> selectWfDefinitionList(WfDefinition query) {
        return wfDefinitionMapper.selectWfDefinitionList(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertWfDefinition(WfDefinition def) {
        def.setEngineType(WfEngineTypes.normalize(def.getEngineType()));
        validateDefinitionContent(def);
        def.setVersion(nextVersion(def.getDefKey()));
        def.setStatus(WfConstants.DEF_DRAFT);
        if (def.getSortOrder() == null) {
            def.setSortOrder(0);
        }
        def.setCreateTime(DateUtils.getNowDate());
        insertDefinitionGuarded(def);
        refreshNodeAssigneeConfig(def.getDefId(), def.getContent(), def.getEngineType());
        wfDefinitionCache.evict(def.getDefId());
        return 1;
    }

    /**
     * 依赖 wf_definition.uk_def_key_version 唯一约束兜底并发发布产生重复版本。
     */
    private void insertDefinitionGuarded(WfDefinition def) {
        try {
            wfDefinitionMapper.insertWfDefinition(def);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("流程定义版本已存在，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateWfDefinition(WfDefinition def) {
        WfDefinition db = wfDefinitionMapper.selectWfDefinitionByDefId(def.getDefId());
        if (db == null) {
            throw new ServiceException("流程定义不存在");
        }
        if (def.getDefKey() != null && !def.getDefKey().equals(db.getDefKey())) {
            throw new ServiceException("定义键不允许修改");
        }
        if (def.getEngineType() != null
                && !WfEngineTypes.normalize(def.getEngineType()).equals(WfEngineTypes.normalize(db.getEngineType()))) {
            throw new ServiceException("引擎类型不允许修改，请新建流程定义");
        }
        if (def.getContent() != null && WfConstants.DEF_PUBLISHED.equals(db.getStatus())
                && !def.getContent().equals(db.getContent())) {
            throw new ServiceException("已发布版本不可直接改流程图，请先创建新版本");
        }
        if (def.getContent() != null) {
            WfDefinition probe = new WfDefinition();
            probe.setEngineType(def.getEngineType() != null ? def.getEngineType() : db.getEngineType());
            probe.setContent(def.getContent());
            validateDefinitionContent(probe);
        }
        if (def.getVersion() != null && !def.getVersion().equals(db.getVersion())) {
            throw new ServiceException("版本号不允许手工修改");
        }
        if (def.getStatus() != null && !def.getStatus().equals(db.getStatus())) {
            throw new ServiceException("状态不允许在编辑接口修改，请使用发布/归档操作");
        }
        def.setVersion(null);
        def.setStatus(null);
        // 引擎类型已校验不允许变更，置空避免大小写差异写回
        def.setEngineType(null);
        def.setUpdateTime(DateUtils.getNowDate());
        int rows = wfDefinitionMapper.updateWfDefinition(def);
        if (def.getContent() != null) {
            refreshNodeAssigneeConfig(def.getDefId(), def.getContent(), db.getEngineType());
        }
        wfDefinitionCache.evict(def.getDefId());
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteWfDefinitionByDefIds(Long[] defIds) {
        int rows = 0;
        if (defIds != null) {
            for (Long id : defIds) {
                WfDefinition db = wfDefinitionMapper.selectWfDefinitionByDefId(id);
                if (db == null) {
                    continue;
                }
                if (WfConstants.DEF_PUBLISHED.equals(db.getStatus())) {
                    throw new ServiceException("已发布版本不可删除，请先归档");
                }
                if (wfInstanceMapper.countByDefId(id) > 0) {
                    throw new ServiceException("存在流程实例引用，禁止删除");
                }
                wfDefinitionMapper.deleteNodeAssigneeByDefId(id);
                rows += wfDefinitionMapper.deleteWfDefinitionByDefId(id);
                wfDefinitionCache.evict(id);
            }
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDraftVersion(Long sourceDefId, String username) {
        WfDefinition src = wfDefinitionMapper.selectWfDefinitionByDefId(sourceDefId);
        if (src == null) {
            throw new ServiceException("流程定义不存在");
        }
        validateDefinitionContent(src);
        WfDefinition draft = new WfDefinition();
        draft.setDefKey(src.getDefKey());
        draft.setEngineType(WfEngineTypes.normalize(src.getEngineType()));
        draft.setCategoryCode(src.getCategoryCode());
        draft.setName(src.getName());
        draft.setDefaultBusinessType(src.getDefaultBusinessType());
        draft.setVersion(nextVersion(src.getDefKey()));
        draft.setStatus(WfConstants.DEF_DRAFT);
        draft.setSortOrder(src.getSortOrder());
        draft.setIcon(src.getIcon());
        draft.setContent(src.getContent());
        draft.setRemark(src.getRemark());
        draft.setCreateBy(username);
        draft.setCreateTime(DateUtils.getNowDate());
        insertDefinitionGuarded(draft);
        refreshNodeAssigneeConfig(draft.getDefId(), draft.getContent(), draft.getEngineType());
        return draft.getDefId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int publishDefinition(Long defId, String username) {
        WfDefinition db = wfDefinitionMapper.selectWfDefinitionByDefId(defId);
        if (db == null) {
            throw new ServiceException("流程定义不存在");
        }
        if (WfEngineTypes.isBpmn(db.getEngineType())) {
            wfFlowableDefinitionSupport.deployOnPublish(db);
        } else {
            WfGraphEngine.parse(db.getContent());
        }
        db.setStatus(WfConstants.DEF_PUBLISHED);
        db.setUpdateBy(username);
        db.setUpdateTime(DateUtils.getNowDate());
        int rows = wfDefinitionMapper.updateWfDefinition(db);
        archiveOtherPublishedVersions(db.getDefKey(), defId, username);
        wfDefinitionCache.evict(defId);
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveDefinition(Long defId, String username) {
        WfDefinition db = wfDefinitionMapper.selectWfDefinitionByDefId(defId);
        if (db == null) {
            throw new ServiceException("流程定义不存在");
        }
        if (wfInstanceMapper.countRunningByDefId(defId) > 0) {
            throw new ServiceException("当前定义仍有运行中实例，不能归档");
        }
        db.setStatus(WfConstants.DEF_ARCHIVED);
        db.setUpdateBy(username);
        db.setUpdateTime(DateUtils.getNowDate());
        int rows = wfDefinitionMapper.updateWfDefinition(db);
        wfDefinitionCache.evict(defId);
        return rows;
    }

    @Override
    public Map<String, Object> validateGraph(WfValidateGraphBody body) {
        String engineType = WfEngineTypes.normalize(body.getEngineType());
        Map<String, Object> result = new HashMap<>(8);
        result.put("engineType", engineType);
        if (WfEngineTypes.isBpmn(engineType)) {
            WfBpmnContentValidator.validate(body.getContent());
            WfFlowableBpmnSupport.assertProcessIdMatchesDefKey(body.getContent(), body.getDefKey());
            result.put("taskCount", WfFlowableBpmnSupport.userTaskCount(body.getContent()));
            result.put("firstTaskNodeId", WfFlowableBpmnSupport.firstUserTaskId(body.getContent()));
            result.put("processId", WfFlowableBpmnSupport.extractProcessId(body.getContent()));
            return result;
        }
        WfGraphDefinition graph = WfGraphEngine.parse(body.getContent());
        result.put("taskCount", WfGraphEngine.taskNodeCount(graph));
        result.put("firstTaskNodeId", WfGraphEngine.firstUserTaskNodeId(graph));
        result.put("startNode", graph.getStartNode());
        return result;
    }

    private void validateDefinitionContent(WfDefinition def) {
        if (def == null || StringUtils.isEmpty(def.getContent())) {
            throw new ServiceException("流程图内容不能为空");
        }
        if (WfEngineTypes.isBpmn(def.getEngineType())) {
            WfBpmnContentValidator.validate(def.getContent());
        } else {
            WfGraphEngine.parse(def.getContent());
        }
    }

    private void refreshNodeAssigneeConfig(Long defId, String content, String engineType) {
        if (defId == null) {
            return;
        }
        wfDefinitionMapper.deleteNodeAssigneeByDefId(defId);
        if (WfEngineTypes.isBpmn(engineType)) {
            return;
        }
        List<Map<String, Object>> rows = buildNodeAssigneeRows(defId, content);
        if (!rows.isEmpty()) {
            wfDefinitionMapper.insertNodeAssigneeBatch(rows);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildNodeAssigneeRows(Long defId, String content) {
        if (defId == null || StringUtils.isEmpty(content)) {
            return Collections.emptyList();
        }
        try {
            Map<String, Object> root = WfJsonUtils.mapper().readValue(content,
                    new TypeReference<Map<String, Object>>() {
                    });
            Object nodesObj = root.get("nodes");
            if (!(nodesObj instanceof Map<?, ?>)) {
                return Collections.emptyList();
            }
            Map<String, Object> nodes = (Map<String, Object>) nodesObj;
            List<Map<String, Object>> rows = new ArrayList<>();
            Set<String> dedup = new LinkedHashSet<>();
            for (Map.Entry<String, Object> entry : nodes.entrySet()) {
                String nodeId = safeText(entry.getKey());
                if (StringUtils.isEmpty(nodeId) || !(entry.getValue() instanceof Map<?, ?>)) {
                    continue;
                }
                Map<String, Object> node = (Map<String, Object>) entry.getValue();
                if (!"task".equalsIgnoreCase(safeText(node.get("type")))) {
                    continue;
                }
                int sortOrder = 0;

                Object configListObj = node.get("assigneeConfigs");
                if (configListObj instanceof Collection<?>) {
                    for (Object configObj : (Collection<?>) configListObj) {
                        if (!(configObj instanceof Map<?, ?>)) {
                            continue;
                        }
                        Map<String, Object> cfg = (Map<String, Object>) configObj;
                        String assigneeType = safeText(cfg.get("assigneeType"));
                        if (StringUtils.isEmpty(assigneeType)) {
                            assigneeType = safeText(cfg.get("type"));
                        }
                        Object assigneeValue = cfg.containsKey("assigneeValue") ? cfg.get("assigneeValue")
                                : cfg.get("value");
                        int baseSort = parseSortOrder(cfg.get("sortOrder"), sortOrder);
                        sortOrder = Math.max(sortOrder, appendAssigneeValues(rows, dedup, defId, nodeId, assigneeType,
                                assigneeValue, baseSort));
                    }
                }

                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, safeText(node.get("assigneeType")),
                        node.get("assigneeValue"), sortOrder);
                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, "USER", node.get("assigneeUserId"),
                        sortOrder);
                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, "USER", node.get("assigneeUserIds"),
                        sortOrder);
                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, "ROLE", node.get("assigneeRoleKey"),
                        sortOrder);
                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, "ROLE", node.get("assigneeRoleKeys"),
                        sortOrder);
                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, "DEPT", node.get("assigneeDeptId"),
                        sortOrder);
                sortOrder = appendAssigneeValues(rows, dedup, defId, nodeId, "DEPT", node.get("assigneeDeptIds"),
                        sortOrder);

                if (isTrueValue(node.get("parentDeptApprover"))) {
                    appendSingleAssigneeRow(rows, dedup, defId, nodeId, "PARENT_DEPT", "starter", sortOrder);
                }
            }
            return rows;
        } catch (Exception e) {
            throw new ServiceException("流程图节点审批人配置解析失败: " + e.getMessage());
        }
    }

    private int appendAssigneeValues(List<Map<String, Object>> rows, Set<String> dedup, Long defId, String nodeId,
                                     String assigneeType, Object assigneeValue, int sortOrder) {
        if (assigneeValue == null) {
            return sortOrder;
        }
        int nextSort = sortOrder;
        if (assigneeValue instanceof Collection<?>) {
            for (Object item : (Collection<?>) assigneeValue) {
                nextSort = appendAssigneeValues(rows, dedup, defId, nodeId, assigneeType, item, nextSort);
            }
            return nextSort;
        }
        String valueText = safeText(assigneeValue);
        if (StringUtils.isEmpty(valueText)) {
            return nextSort;
        }
        if (valueText.contains(",")) {
            String[] values = valueText.split(",");
            for (String item : values) {
                nextSort = appendSingleAssigneeRow(rows, dedup, defId, nodeId, assigneeType, item, nextSort);
            }
            return nextSort;
        }
        return appendSingleAssigneeRow(rows, dedup, defId, nodeId, assigneeType, valueText, nextSort);
    }

    private int appendSingleAssigneeRow(List<Map<String, Object>> rows, Set<String> dedup, Long defId, String nodeId,
                                        String assigneeType, Object assigneeValue, int sortOrder) {
        String normalizedType = normalizeAssigneeType(assigneeType);
        String normalizedValue = safeText(assigneeValue);
        if (StringUtils.isEmpty(normalizedType) || StringUtils.isEmpty(normalizedValue)) {
            return sortOrder;
        }
        String dedupKey = defId + "|" + nodeId + "|" + normalizedType + "|" + normalizedValue;
        if (dedup.add(dedupKey)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("defId", defId);
            row.put("nodeId", nodeId);
            row.put("assigneeType", normalizedType);
            row.put("assigneeValue", normalizedValue);
            row.put("sortOrder", sortOrder);
            rows.add(row);
        }
        return sortOrder + 1;
    }

    private String normalizeAssigneeType(String assigneeType) {
        String type = safeText(assigneeType).toUpperCase(Locale.ROOT);
        if (StringUtils.isEmpty(type)) {
            return "";
        }
        if ("PARENTDEPT".equals(type) || "PARENT-DEPT".equals(type)) {
            return "PARENT_DEPT";
        }
        return type;
    }

    private int parseSortOrder(Object raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(String.valueOf(raw).trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private boolean isTrueValue(Object raw) {
        if (raw instanceof Boolean) {
            return (Boolean) raw;
        }
        String s = safeText(raw);
        return "1".equals(s) || "true".equalsIgnoreCase(s) || "yes".equalsIgnoreCase(s)
                || "y".equalsIgnoreCase(s);
    }

    private String safeText(Object raw) {
        return raw == null ? "" : String.valueOf(raw).trim();
    }

    private int nextVersion(String defKey) {
        Integer max = wfDefinitionMapper.selectMaxVersionByDefKey(defKey);
        return max == null ? 1 : max + 1;
    }

    private void archiveOtherPublishedVersions(String defKey, Long excludeDefId, String username) {
        wfDefinitionMapper.updateStatusByDefKeyExcludeDefId(defKey, WfConstants.DEF_PUBLISHED, WfConstants.DEF_ARCHIVED,
                excludeDefId, username, DateUtils.getNowDate());
    }
}
