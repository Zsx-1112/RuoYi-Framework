package com.ruoyi.workflow.engine;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WfNodeSpec {
    private String type;
    private String name;
    private Long assigneeUserId;
    private List<Long> assigneeUserIds;
    private String signType;
    private String next;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getAssigneeUserId() {
        return assigneeUserId;
    }

    public void setAssigneeUserId(Long assigneeUserId) {
        this.assigneeUserId = assigneeUserId;
    }

    public List<Long> getAssigneeUserIds() {
        return assigneeUserIds;
    }

    public void setAssigneeUserIds(List<Long> assigneeUserIds) {
        this.assigneeUserIds = assigneeUserIds;
    }

    public String getSignType() {
        return signType;
    }

    public void setSignType(String signType) {
        this.signType = signType;
    }

    public String getNext() {
        return next;
    }

    public void setNext(String next) {
        this.next = next;
    }
}
