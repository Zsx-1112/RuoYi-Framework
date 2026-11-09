package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * AI单题重生请求参数。
 *
 * @author ruoyi
 */
public class AiQuestionRegenerateDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    @NotNull(message = "题目序号不能为空")
    @Min(value = 0, message = "题目序号不能小于0")
    private Integer questionIndex;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Integer getQuestionIndex() {
        return questionIndex;
    }

    public void setQuestionIndex(Integer questionIndex) {
        this.questionIndex = questionIndex;
    }
}
