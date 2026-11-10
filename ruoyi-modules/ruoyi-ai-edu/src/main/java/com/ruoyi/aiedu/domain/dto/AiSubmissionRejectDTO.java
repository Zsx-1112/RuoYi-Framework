package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 教师打回作业参数。
 *
 * @author ruoyi
 */
public class AiSubmissionRejectDTO {

    @NotNull(message = "提交记录ID不能为空")
    private Long submissionId;

    /**
     * 打回原因，学生端会直接展示。
     */
    @NotBlank(message = "请填写打回原因")
    @Size(max = 500, message = "打回原因不能超过 500 个字符")
    private String reason;

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
