package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 家长提交绑定申请。
 *
 * @author ruoyi
 */
public class AiParentBindApplyDTO {

    /** 学生手机号，用于定位学生账号 */
    @NotBlank(message = "请填写学生手机号")
    @Size(max = 20, message = "手机号过长")
    private String studentPhone;

    /** 与学生关系：父亲/母亲/其他 */
    @Size(max = 16, message = "关系描述过长")
    private String relation;

    public String getStudentPhone() {
        return studentPhone;
    }

    public void setStudentPhone(String studentPhone) {
        this.studentPhone = studentPhone;
    }

    public String getRelation() {
        return relation;
    }

    public void setRelation(String relation) {
        this.relation = relation;
    }
}
