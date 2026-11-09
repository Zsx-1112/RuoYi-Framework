package com.ruoyi.aiedu.domain;

import java.util.Date;

/**
 * AI题库存储。
 *
 * @author ruoyi
 */
public class AiQuestionBank {
    private Long bankId;
    private Long userId;
    private Long questionRecordId;
    private Integer questionIndex;
    private String questionJson;
    private String createBy;
    private Date createTime;

    public Long getBankId() {
        return bankId;
    }

    public void setBankId(Long bankId) {
        this.bankId = bankId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getQuestionRecordId() {
        return questionRecordId;
    }

    public void setQuestionRecordId(Long questionRecordId) {
        this.questionRecordId = questionRecordId;
    }

    public Integer getQuestionIndex() {
        return questionIndex;
    }

    public void setQuestionIndex(Integer questionIndex) {
        this.questionIndex = questionIndex;
    }

    public String getQuestionJson() {
        return questionJson;
    }

    public void setQuestionJson(String questionJson) {
        this.questionJson = questionJson;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
