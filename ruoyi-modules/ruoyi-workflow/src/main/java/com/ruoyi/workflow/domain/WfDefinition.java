package com.ruoyi.workflow.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * wf_definition
 *
 * @author ruoyi
 */
public class WfDefinition extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long defId;

    @NotBlank(message = "defKey required")
    @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]{2,63}$", message = "defKey format invalid")
    private String defKey;

    /**
     * LINEAR or BPMN
     */
    private String engineType;

    /**
     * Tab / category code, e.g. hr, finance (see dict wf_process_category)
     */
    private String categoryCode;

    @NotBlank(message = "name required")
    private String name;

    /**
     * Default businessType when starting an instance from this definition
     */
    @NotBlank(message = "defaultBusinessType required")
    private String defaultBusinessType;

    private Integer version;

    private String status;

    /**
     * Display order in start portal
     */
    private Integer sortOrder;

    /**
     * Optional icon identifier for portal cards
     */
    private String icon;

    @NotBlank(message = "content required")
    private String content;

    public Long getDefId() {
        return defId;
    }

    public void setDefId(Long defId) {
        this.defId = defId;
    }

    public String getDefKey() {
        return defKey;
    }

    public void setDefKey(String defKey) {
        this.defKey = defKey;
    }

    public String getEngineType() {
        return engineType;
    }

    public void setEngineType(String engineType) {
        this.engineType = engineType;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDefaultBusinessType() {
        return defaultBusinessType;
    }

    public void setDefaultBusinessType(String defaultBusinessType) {
        this.defaultBusinessType = defaultBusinessType;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE).append("defId", defId).append("defKey", defKey)
                .append("name", name).append("version", version).append("status", status).toString();
    }
}
