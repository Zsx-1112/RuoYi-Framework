package com.ruoyi.aiedu.domain.vo;

import java.util.List;

/**
 * AI备课结果。
 *
 * @author ruoyi
 */
public class AiLessonGenerateVO {
    private Long recordId;
    private String grade;
    private String subject;
    private String lessonTitle;
    private Integer duration;
    private String style;
    private String focusText;
    private String createdAt;
    private String title;
    private List<String> objectives;
    private List<String> keyPoints;
    private List<AiLessonProcessVO> process;
    private List<String> homework;
    /**
     * 是否为降级结果：true 表示本次内容由内置模板兜底生成，并非模型真实产出。
     * 前端据此展示提示，避免把兜底文案当作 AI 结果。
     */
    private Boolean degraded;
    /**
     * 降级原因（仅 degraded=true 时有值）。
     */
    private String degradedReason;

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

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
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

    public Boolean getDegraded() {
        return degraded;
    }

    public void setDegraded(Boolean degraded) {
        this.degraded = degraded;
    }

    public String getDegradedReason() {
        return degradedReason;
    }

    public void setDegradedReason(String degradedReason) {
        this.degradedReason = degradedReason;
    }
}
