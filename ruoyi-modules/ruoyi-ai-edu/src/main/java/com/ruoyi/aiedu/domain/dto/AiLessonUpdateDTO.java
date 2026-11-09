package com.ruoyi.aiedu.domain.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.ruoyi.aiedu.domain.vo.AiLessonProcessVO;

/**
 * AI备课结果更新请求参数。
 *
 * @author ruoyi
 */
public class AiLessonUpdateDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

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

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200")
    private String title;

    @NotNull(message = "教学目标不能为空")
    @Size(min = 1, message = "教学目标至少保留一项")
    private List<String> objectives;

    @NotNull(message = "重点难点不能为空")
    @Size(min = 1, message = "重点难点至少保留一项")
    private List<String> keyPoints;

    @NotNull(message = "课堂流程不能为空")
    @Size(min = 1, message = "课堂流程至少保留一项")
    private List<AiLessonProcessVO> process;

    @NotNull(message = "课后任务不能为空")
    @Size(min = 1, message = "课后任务至少保留一项")
    private List<String> homework;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getObjectives() {
        return objectives;
    }

    public void setObjectives(List<String> objectives) {
        this.objectives = objectives;
    }

    public List<String> getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(List<String> keyPoints) {
        this.keyPoints = keyPoints;
    }

    public List<AiLessonProcessVO> getProcess() {
        return process;
    }

    public void setProcess(List<AiLessonProcessVO> process) {
        this.process = process;
    }

    public List<String> getHomework() {
        return homework;
    }

    public void setHomework(List<String> homework) {
        this.homework = homework;
    }
}
