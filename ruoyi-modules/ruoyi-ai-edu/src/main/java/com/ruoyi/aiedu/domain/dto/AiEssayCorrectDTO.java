package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * AI作文批改请求参数。
 *
 * @author ruoyi
 */
public class AiEssayCorrectDTO {
    @Size(max = 40, message = "学生姓名长度不能超过40")
    private String name;

    @NotBlank(message = "年级不能为空")
    private String grade;

    @NotBlank(message = "作文类型不能为空")
    private String type;

    @NotBlank(message = "作文内容不能为空")
    @Size(min = 50, max = 10000, message = "作文内容长度需在50-10000字符之间")
    private String text;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
