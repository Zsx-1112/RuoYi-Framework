package com.ruoyi.workflow.domain;

import java.util.Date;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 流程任务对象 wf_task
 *
 * @author ruoyi
 */
public class WfTask extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long taskId;
    private String engineTaskId;
    private Long instanceId;
    private String nodeId;
    private String nodeName;
    private Long assigneeUserId;
    private String status;
    private String taskType;

    private Long parentTaskId;

    private Long originalAssignee;
    private String comment;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;

    /**
     * 列表展示：实例标题
     */
    private String instanceTitle;
    /**
     * 列表展示：业务类型
     */
    private String businessType;
    /**
     * 列表展示：业务主键
     */
    private String businessKey;
    /**
     * 列表展示：流程定义Key
     */
    private String defKey;

    /**
     * 列表展示：经办人登录名
     */
    private String assigneeUserName;

    /**
     * 列表展示：经办人昵称
     */
    private String assigneeNickName;

    private Long startUserId;

    private String startUserName;

    private String startNickName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getEngineTaskId() {
        return engineTaskId;
    }

    public void setEngineTaskId(String engineTaskId) {
        this.engineTaskId = engineTaskId;
    }

    public Long getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(Long instanceId) {
        this.instanceId = instanceId;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public Long getAssigneeUserId() {
        return assigneeUserId;
    }

    public void setAssigneeUserId(Long assigneeUserId) {
        this.assigneeUserId = assigneeUserId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public Long getParentTaskId() {
        return parentTaskId;
    }

    public void setParentTaskId(Long parentTaskId) {
        this.parentTaskId = parentTaskId;
    }

    public Long getOriginalAssignee() {
        return originalAssignee;
    }

    public void setOriginalAssignee(Long originalAssignee) {
        this.originalAssignee = originalAssignee;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(Date finishTime) {
        this.finishTime = finishTime;
    }

    public String getInstanceTitle() {
        return instanceTitle;
    }

    public void setInstanceTitle(String instanceTitle) {
        this.instanceTitle = instanceTitle;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public void setBusinessKey(String businessKey) {
        this.businessKey = businessKey;
    }

    public String getDefKey() {
        return defKey;
    }

    public void setDefKey(String defKey) {
        this.defKey = defKey;
    }

    public String getAssigneeUserName() {
        return assigneeUserName;
    }

    public void setAssigneeUserName(String assigneeUserName) {
        this.assigneeUserName = assigneeUserName;
    }

    public String getAssigneeNickName() {
        return assigneeNickName;
    }

    public void setAssigneeNickName(String assigneeNickName) {
        this.assigneeNickName = assigneeNickName;
    }

    public Long getStartUserId() {
        return startUserId;
    }

    public void setStartUserId(Long startUserId) {
        this.startUserId = startUserId;
    }

    public String getStartUserName() {
        return startUserName;
    }

    public void setStartUserName(String startUserName) {
        this.startUserName = startUserName;
    }

    public String getStartNickName() {
        return startNickName;
    }

    public void setStartNickName(String startNickName) {
        this.startNickName = startNickName;
    }

    public Date getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE).append("taskId", taskId)
                .append("instanceId", instanceId).append("nodeId", nodeId).append("status", status)
                .append("taskType", taskType).append("parentTaskId", parentTaskId)
                .append("originalAssignee", originalAssignee)
                .toString();
    }
}
