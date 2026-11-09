package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;

public class AiTemplateSaveDTO {
    private Long templateId;

    @NotBlank(message = "模块类型不能为空")
    private String moduleType;

    @NotBlank(message = "模板名称不能为空")
    private String name;

    @NotBlank(message = "模板内容不能为空")
    private String payloadJson;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }
}
