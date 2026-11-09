package com.ruoyi.workflow.domain.dto;

import java.io.Serial;
import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;

/**
 * 校验流程图请求体。
 *
 * @author ruoyi
 */
public class WfValidateGraphBody implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * LINEAR or BPMN; defaults to LINEAR when blank
     */
    private String engineType;

    @NotBlank
    private String content;

    /**
     * Optional: BPMN process id must match defKey when provided
     */
    private String defKey;

    public String getEngineType() {
        return engineType;
    }

    public void setEngineType(String engineType) {
        this.engineType = engineType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDefKey() {
        return defKey;
    }

    public void setDefKey(String defKey) {
        this.defKey = defKey;
    }
}
