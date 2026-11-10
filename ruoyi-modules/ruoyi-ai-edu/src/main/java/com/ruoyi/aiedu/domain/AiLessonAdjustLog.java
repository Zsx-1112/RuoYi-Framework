package com.ruoyi.aiedu.domain;

import java.util.Date;

/**
 * 班级课时调整流水。
 *
 * @author ruoyi
 */
public class AiLessonAdjustLog {
    private Long id;
    private Long classId;
    private Long studentUserId;
    private Integer changeLessons;
    private Integer beforeTotal;
    private Integer beforeUsed;
    private Integer beforeRemain;
    private Integer afterTotal;
    private Integer afterUsed;
    private Integer afterRemain;
    private String changeType;
    private String remark;
    private Long operatorId;
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getStudentUserId() {
        return studentUserId;
    }

    public void setStudentUserId(Long studentUserId) {
        this.studentUserId = studentUserId;
    }

    public Integer getChangeLessons() {
        return changeLessons;
    }

    public void setChangeLessons(Integer changeLessons) {
        this.changeLessons = changeLessons;
    }

    public Integer getBeforeTotal() {
        return beforeTotal;
    }

    public void setBeforeTotal(Integer beforeTotal) {
        this.beforeTotal = beforeTotal;
    }

    public Integer getBeforeUsed() {
        return beforeUsed;
    }

    public void setBeforeUsed(Integer beforeUsed) {
        this.beforeUsed = beforeUsed;
    }

    public Integer getBeforeRemain() {
        return beforeRemain;
    }

    public void setBeforeRemain(Integer beforeRemain) {
        this.beforeRemain = beforeRemain;
    }

    public Integer getAfterTotal() {
        return afterTotal;
    }

    public void setAfterTotal(Integer afterTotal) {
        this.afterTotal = afterTotal;
    }

    public Integer getAfterUsed() {
        return afterUsed;
    }

    public void setAfterUsed(Integer afterUsed) {
        this.afterUsed = afterUsed;
    }

    public Integer getAfterRemain() {
        return afterRemain;
    }

    public void setAfterRemain(Integer afterRemain) {
        this.afterRemain = afterRemain;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
