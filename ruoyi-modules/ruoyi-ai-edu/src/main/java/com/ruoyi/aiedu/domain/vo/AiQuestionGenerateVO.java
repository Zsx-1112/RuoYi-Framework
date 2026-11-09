package com.ruoyi.aiedu.domain.vo;

import java.util.List;

/**
 * AI出题结果。
 *
 * @author ruoyi
 */
public class AiQuestionGenerateVO {
    private Long recordId;
    private String grade;
    private String subject;
    private String title;
    private String sourceText;
    private String createdAt;
    private List<AiQuestionItemVO> questions;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSourceText() {
        return sourceText;
    }

    public void setSourceText(String sourceText) {
        this.sourceText = sourceText;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<AiQuestionItemVO> getQuestions() {
        return questions;
    }

    public void setQuestions(List<AiQuestionItemVO> questions) {
        this.questions = questions;
    }
}
