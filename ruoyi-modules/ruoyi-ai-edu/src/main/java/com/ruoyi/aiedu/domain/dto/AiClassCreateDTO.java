package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 创建班级参数。
 *
 * @author ruoyi
 */
public class AiClassCreateDTO {

    @NotBlank(message = "班级名称不能为空")
    @Size(max = 64, message = "班级名称不能超过 64 个字符")
    private String className;

    @Size(max = 32, message = "年级长度不能超过 32")
    private String grade;

    @Size(max = 32, message = "学科长度不能超过 32")
    private String subject;

    @Size(max = 255, message = "备注长度不能超过 255")
    private String remark;

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
