package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 学生提交作业参数。
 *
 * @author ruoyi
 */
public class AiSubmissionSubmitDTO {

    @NotNull(message = "作业ID不能为空")
    private Long assignmentId;

    @Size(max = 65535, message = "作答内容过长")
    private String answerContent;

    @Size(max = 512, message = "附件链接过长")
    private String attachUrl;

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAnswerContent() {
        return answerContent;
    }

    public void setAnswerContent(String answerContent) {
        this.answerContent = answerContent;
    }

    public String getAttachUrl() {
        return attachUrl;
    }

    public void setAttachUrl(String attachUrl) {
        this.attachUrl = attachUrl;
    }
}
