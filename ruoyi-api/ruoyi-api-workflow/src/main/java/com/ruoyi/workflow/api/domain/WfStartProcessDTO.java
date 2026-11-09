package com.ruoyi.workflow.api.domain;

import java.io.Serial;
import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for starting a process (Feign / inner).
 *
 * @author ruoyi
 */
public class WfStartProcessDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "defKey is required")
    @Size(max = 64, message = "defKey must not exceed 64 characters")
    private String defKey;

    @NotBlank(message = "businessType is required")
    @Size(max = 64, message = "businessType must not exceed 64 characters")
    private String businessType;

    /**
     * 业务单据主键，用于幂等防重（同一 businessType+businessKey 仅允许一个运行中实例）。
     */
    @NotBlank(message = "businessKey is required")
    @Size(max = 128, message = "businessKey must not exceed 128 characters")
    private String businessKey;
    /**
     * 可选；对应 wf_instance.title 列宽度 256
     */
    @Size(max = 256, message = "title must not exceed 256 characters")
    private String title;

    @NotNull(message = "startUserId is required")
    private Long startUserId;

    @Size(max = 20000, message = "variablesJson must not exceed 20000 characters")
    private String variablesJson;

    public String getDefKey() {
        return defKey;
    }

    public void setDefKey(String defKey) {
        this.defKey = defKey;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getStartUserId() {
        return startUserId;
    }

    public void setStartUserId(Long startUserId) {
        this.startUserId = startUserId;
    }

    public String getVariablesJson() {
        return variablesJson;
    }

    public void setVariablesJson(String variablesJson) {
        this.variablesJson = variablesJson;
    }
}
