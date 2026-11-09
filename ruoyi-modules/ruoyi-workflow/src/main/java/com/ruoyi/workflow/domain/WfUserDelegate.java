
package com.ruoyi.workflow.domain;

import java.util.Date;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 用户委托代理对象 wf_user_delegate
 *
 * @author ruoyi
 * @since 2026-04-29
 */
public class WfUserDelegate extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long delegateId;

    @NotNull(message = "delegatorId required")
    private Long delegatorId;

    @NotNull(message = "delegateToId required")
    private Long delegateToId;

    @NotNull(message = "startTime required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @NotNull(message = "endTime required")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    private String processDefKey;

    @Pattern(regexp = "^[01]$", message = "enabled must be 0 or 1")
    private String enabled;

    private String delegatorUserName;

    private String delegatorNickName;

    private String delegateToUserName;

    private String delegateToNickName;

    public Long getDelegateId() {
        return delegateId;
    }

    public void setDelegateId(Long delegateId) {
        this.delegateId = delegateId;
    }

    public Long getDelegatorId() {
        return delegatorId;
    }

    public void setDelegatorId(Long delegatorId) {
        this.delegatorId = delegatorId;
    }

    public Long getDelegateToId() {
        return delegateToId;
    }

    public void setDelegateToId(Long delegateToId) {
        this.delegateToId = delegateToId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getProcessDefKey() {
        return processDefKey;
    }

    public void setProcessDefKey(String processDefKey) {
        this.processDefKey = processDefKey;
    }

    public String getEnabled() {
        return enabled;
    }

    public void setEnabled(String enabled) {
        this.enabled = enabled;
    }

    public String getDelegatorUserName() {
        return delegatorUserName;
    }

    public void setDelegatorUserName(String delegatorUserName) {
        this.delegatorUserName = delegatorUserName;
    }

    public String getDelegatorNickName() {
        return delegatorNickName;
    }

    public void setDelegatorNickName(String delegatorNickName) {
        this.delegatorNickName = delegatorNickName;
    }

    public String getDelegateToUserName() {
        return delegateToUserName;
    }

    public void setDelegateToUserName(String delegateToUserName) {
        this.delegateToUserName = delegateToUserName;
    }

    public String getDelegateToNickName() {
        return delegateToNickName;
    }

    public void setDelegateToNickName(String delegateToNickName) {
        this.delegateToNickName = delegateToNickName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE).append("delegateId", delegateId)
                .append("delegatorId", delegatorId).append("delegateToId", delegateToId)
                .append("startTime", startTime).append("endTime", endTime).append("processDefKey", processDefKey)
                .append("enabled", enabled).toString();
    }
}

