package com.ruoyi.aiedu.domain.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.ruoyi.aiedu.domain.vo.AiQuestionItemVO;

/**
 * AI题目结果更新请求参数。
 *
 * @author ruoyi
 */
public class AiQuestionUpdateDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    @NotNull(message = "题目列表不能为空")
    @Size(min = 1, message = "题目列表至少保留一题")
    private List<AiQuestionItemVO> questions;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public List<AiQuestionItemVO> getQuestions() {
        return questions;
    }

    public void setQuestions(List<AiQuestionItemVO> questions) {
        this.questions = questions;
    }
}
