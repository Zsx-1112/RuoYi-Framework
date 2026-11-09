package com.ruoyi.workflow.service;

import java.util.List;
import java.util.Map;

import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.domain.dto.WfValidateGraphBody;

/**
 * 流程定义
 *
 * @author ruoyi
 */
public interface IWfDefinitionService {
    WfDefinition selectWfDefinitionByDefId(Long defId);

    List<WfDefinition> selectWfDefinitionList(WfDefinition query);

    int insertWfDefinition(WfDefinition def);

    int updateWfDefinition(WfDefinition def);

    int deleteWfDefinitionByDefIds(Long[] defIds);

    Long createDraftVersion(Long sourceDefId, String username);

    int publishDefinition(Long defId, String username);

    int archiveDefinition(Long defId, String username);

    Map<String, Object> validateGraph(WfValidateGraphBody body);
}
