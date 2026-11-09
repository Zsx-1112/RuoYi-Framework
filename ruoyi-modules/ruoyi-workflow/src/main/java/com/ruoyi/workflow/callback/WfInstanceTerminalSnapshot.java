package com.ruoyi.workflow.callback;

import java.util.Date;

import com.ruoyi.workflow.api.domain.WfInstanceTerminalDTO;
import com.ruoyi.workflow.domain.WfInstance;

/**
 * Immutable terminal snapshot captured before runtime rows are cleared.
 */
public class WfInstanceTerminalSnapshot {

    private Long instanceId;
    private Long defId;
    private String defKey;
    private String engineType;
    private String businessType;
    private String businessKey;
    private String title;
    private String status;
    private Long startUserId;
    private String variablesJson;
    private String currentNodeId;
    private String currentNodeName;
    private Date finishedTime;
    private String finishedBy;

    public static WfInstanceTerminalSnapshot from(WfInstance instance) {
        if (instance == null) {
            return null;
        }
        WfInstanceTerminalSnapshot snapshot = new WfInstanceTerminalSnapshot();
        snapshot.instanceId = instance.getInstanceId();
        snapshot.defId = instance.getDefId();
        snapshot.defKey = instance.getDefKey();
        snapshot.engineType = instance.getEngineType();
        snapshot.businessType = instance.getBusinessType();
        snapshot.businessKey = instance.getBusinessKey();
        snapshot.title = instance.getTitle();
        snapshot.status = instance.getStatus();
        snapshot.startUserId = instance.getStartUserId();
        snapshot.variablesJson = instance.getVariablesJson();
        snapshot.currentNodeId = instance.getCurrentNodeId();
        snapshot.currentNodeName = instance.getCurrentNodeName();
        snapshot.finishedTime = instance.getUpdateTime() != null ? instance.getUpdateTime() : instance.getCreateTime();
        snapshot.finishedBy = instance.getUpdateBy() != null ? instance.getUpdateBy() : instance.getCreateBy();
        return snapshot;
    }

    public WfInstanceTerminalDTO toDto() {
        WfInstanceTerminalDTO dto = new WfInstanceTerminalDTO();
        dto.setInstanceId(instanceId);
        dto.setDefId(defId);
        dto.setDefKey(defKey);
        dto.setEngineType(engineType);
        dto.setBusinessType(businessType);
        dto.setBusinessKey(businessKey);
        dto.setTitle(title);
        dto.setStatus(status);
        dto.setStartUserId(startUserId);
        dto.setVariablesJson(variablesJson);
        dto.setCurrentNodeId(currentNodeId);
        dto.setCurrentNodeName(currentNodeName);
        dto.setFinishedTime(finishedTime);
        dto.setFinishedBy(finishedBy);
        return dto;
    }

    public Long getInstanceId() {
        return instanceId;
    }

    public String getBusinessType() {
        return businessType;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public String getStatus() {
        return status;
    }
}
