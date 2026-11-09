package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotNull;

public class AiTemplateUseDTO {
    @NotNull(message = "模板ID不能为空")
    private Long templateId;

    private String moduleType;

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }
}
