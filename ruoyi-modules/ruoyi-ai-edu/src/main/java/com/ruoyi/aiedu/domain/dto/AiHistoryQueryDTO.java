package com.ruoyi.aiedu.domain.dto;

/**
 * AI历史记录查询参数。
 *
 * @author ruoyi
 */
public class AiHistoryQueryDTO {
    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /**
     * lesson / question / essay
     */
    private String bizType;

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }
}
