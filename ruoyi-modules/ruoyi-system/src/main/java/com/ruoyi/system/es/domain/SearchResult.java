package com.ruoyi.system.es.domain;

import java.util.List;

/**
 * 统一搜索结果VO
 *
 * @author ruoyi
 */
public class SearchResult {

    /**
     * 搜索类型
     */
    private String type;

    /**
     * 总数
     */
    private long total;

    /**
     * 搜索结果列表
     */
    private List<Object> records;

    public SearchResult() {
    }

    public SearchResult(String type, long total, List<Object> records) {
        this.type = type;
        this.total = total;
        this.records = records;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<Object> getRecords() {
        return records;
    }

    public void setRecords(List<Object> records) {
        this.records = records;
    }
}
