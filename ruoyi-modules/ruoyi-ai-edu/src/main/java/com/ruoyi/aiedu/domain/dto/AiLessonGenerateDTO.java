package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * AI备课生成请求参数。
 *
 * @author ruoyi
 */
public class AiLessonGenerateDTO {
    @NotBlank(message = "年级不能为空")
    private String grade;

    @NotBlank(message = "学科不能为空")
    private String subject;

    @NotBlank(message = "课题不能为空")
    @Size(max = 100, message = "课题长度不能超过100")
    private String lessonTitle;

    @NotNull(message = "课时长度不能为空")
    @Min(value = 20, message = "课时长度不能小于20")
    @Max(value = 120, message = "课时长度不能大于120")
    private Integer duration;

    @NotBlank(message = "教学风格不能为空")
    private String style;

    @NotBlank(message = "教学目标说明不能为空")
    @Size(max = 4000, message = "教学目标说明长度不能超过4000")
    private String focusText;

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

    public String getLessonTitle() {
        return lessonTitle;
    }

    public void setLessonTitle(String lessonTitle) {
        this.lessonTitle = lessonTitle;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getFocusText() {
        return focusText;
    }

    public void setFocusText(String focusText) {
        this.focusText = focusText;
    }
}
