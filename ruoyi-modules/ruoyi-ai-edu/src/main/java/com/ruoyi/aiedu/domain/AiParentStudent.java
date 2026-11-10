package com.ruoyi.aiedu.domain;

import java.util.Date;

public class AiParentStudent {
    private Long id;
    private Long parentUserId;
    private Long studentUserId;
    /** 非表字段：绑定时用于校验学生是否在该班级 */
    private Long classId;
    private String relation;
    /** 绑定状态：0待确认 1已生效 2已拒绝，见 {@link ParentBindStatus} */
    private Integer status;
    /** 发起申请人（家长自行申请时为其本人，教师代绑时为教师） */
    private Long applyUserId;
    /** 确认/拒绝人账号 */
    private String confirmBy;
    /** 确认/拒绝时间 */
    private Date confirmTime;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;

    /* ---------- 非表字段：列表展示用 ---------- */
    /** 学生昵称 */
    private String studentName;
    /** 学生手机号（脱敏前，展示层自行处理） */
    private String studentPhone;
    /** 家长昵称 */
    private String parentName;
    /** 学生所在班级名，多个用逗号拼接 */
    private String classNames;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getParentUserId() {
        return parentUserId;
    }

    public void setParentUserId(Long parentUserId) {
        this.parentUserId = parentUserId;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    public String getConfirmBy() {
        return confirmBy;
    }

    public void setConfirmBy(String confirmBy) {
        this.confirmBy = confirmBy;
    }

    public Date getConfirmTime() {
        return confirmTime;
    }

    public void setConfirmTime(Date confirmTime) {
        this.confirmTime = confirmTime;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentPhone() {
        return studentPhone;
    }

    public void setStudentPhone(String studentPhone) {
        this.studentPhone = studentPhone;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getClassNames() {
        return classNames;
    }

    public void setClassNames(String classNames) {
        this.classNames = classNames;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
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

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
