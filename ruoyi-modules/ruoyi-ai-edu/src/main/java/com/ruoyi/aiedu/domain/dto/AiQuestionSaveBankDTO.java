package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotNull;

/**
 * AI题库保存请求参数。
 *
 * @author ruoyi
 */
public class AiQuestionSaveBankDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }
}
