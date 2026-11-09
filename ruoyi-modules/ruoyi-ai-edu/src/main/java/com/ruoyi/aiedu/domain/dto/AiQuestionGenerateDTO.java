package com.ruoyi.aiedu.domain.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * AI出题请求参数。
 *
 * @author ruoyi
 */
public class AiQuestionGenerateDTO {
    @NotBlank(message = "年级不能为空")
    private String grade;

    @NotBlank(message = "学科不能为空")
    private String subject;

    @Size(max = 100, message = "标题长度不能超过100")
    private String title;

    @NotNull(message = "题量不能为空")
    @Min(value = 5, message = "题量不能小于5")
    @Max(value = 20, message = "题量不能大于20")
    private Integer count;

    @NotNull(message = "难度不能为空")
    @Min(value = 1, message = "难度不能小于1")
    @Max(value = 3, message = "难度不能大于3")
    private Integer difficulty;

    @NotEmpty(message = "题型至少选择一个")
    private List<String> types;

    @NotBlank(message = "材料内容不能为空")
    @Size(max = 4000, message = "材料内容长度不能超过4000")
    private String sourceText;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Integer getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }

    public List<String> getTypes() {
        return types;
    }

    public void setTypes(List<String> types) {
        this.types = types;
    }

    public String getSourceText() {
        return sourceText;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }
}
