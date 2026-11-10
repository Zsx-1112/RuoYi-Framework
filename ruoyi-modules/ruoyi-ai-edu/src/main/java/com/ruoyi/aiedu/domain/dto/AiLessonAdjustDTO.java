package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 课时调整请求。
 *
 * @author ruoyi
 */
public class AiLessonAdjustDTO {
    @NotNull
    private Long classId;

    @NotNull
    private Long studentUserId;

    /** 正数充值，负数扣减 */
    @NotNull
    @Min(-1000)
    @Max(1000)
    private Integer changeLessons;

    private String remark;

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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
