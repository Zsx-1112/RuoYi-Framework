package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Date;

/**
 * 布置作业参数。
 *
 * @author ruoyi
 */
public class AiAssignmentPublishDTO {

    @NotNull(message = "班级ID不能为空")
    private Long classId;

    /**
     * QUESTION / LESSON / ESSAY / BANK
     */
    @NotBlank(message = "来源类型不能为空")
    @Pattern(regexp = "^(QUESTION|LESSON|ESSAY|BANK)$", message = "来源类型必须是 QUESTION / LESSON / ESSAY / BANK 之一")
    private String sourceType;

    @NotNull(message = "来源记录ID不能为空")
    private Long sourceId;

    @NotBlank(message = "作业标题不能为空")
    @Size(max = 128, message = "作业标题不能超过 128 个字符")
    private String title;

    @Size(max = 512, message = "作业描述不能超过 512 个字符")
    private String description;

    /**
     * 截止时间，必须在未来；不传表示不限时
     */
    @Future(message = "截止时间必须在未来")
    private Date deadline;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDeadline() {
        return deadline;
    }

    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }
}
