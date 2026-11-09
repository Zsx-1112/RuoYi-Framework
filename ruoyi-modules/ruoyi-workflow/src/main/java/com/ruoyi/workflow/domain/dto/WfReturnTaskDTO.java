package com.ruoyi.workflow.domain.dto;

import java.io.Serial;
import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 退回任务请求。
 *
 * @author ruoyi
 */
public class WfReturnTaskDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull
    private Long taskId;

    @NotBlank
    @Size(max = 64, message = "targetNodeId must not exceed 64 characters")
    private String targetNodeId;

    @NotBlank
    @Size(max = 500, message = "comment must not exceed 500 characters")
    private String comment;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }

    public void setTargetNodeId(String targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
