package com.ruoyi.aiedu.domain;

import java.util.Date;

public class AiConsumption {
    private Long consumptionId;
    private Long studentUserId;
    private Long classId;
    private Long sessionId;
    private Date consumedAt;
    private String source;
    private String createBy;
    private Date createTime;
    /**
     * 非持久化字段：列表查询的归属范围。
     * 非空时只返回「该用户自己的消耗记录」或「该用户所带班级的记录」。
     */
    private Long scopeUserId;

    public Long getScopeUserId() {
        return scopeUserId;
    }

    public void setScopeUserId(Long scopeUserId) {
        this.scopeUserId = scopeUserId;
    }

    public Long getConsumptionId() {
        return consumptionId;
    }

    public void setConsumptionId(Long consumptionId) {
        this.consumptionId = consumptionId;
    }

    public Long getStudentUserId() {
        return studentUserId;
    }

    public void setStudentUserId(Long studentUserId) {
        this.studentUserId = studentUserId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Date getConsumedAt() {
        return consumedAt;
    }

    public void setConsumedAt(Date consumedAt) {
        this.consumedAt = consumedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
