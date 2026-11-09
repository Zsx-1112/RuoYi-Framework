package com.ruoyi.aiedu.domain.vo;

import java.util.Collections;
import java.util.List;

/**
 * AI历史记录分页结果。
 *
 * @author ruoyi
 */
public class AiHistoryPageVO {
    private Long total = 0L;

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private List<AiHistoryItemVO> rows = Collections.emptyList();

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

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

    public List<AiHistoryItemVO> getRows() {
        return rows;
    }

    public void setRows(List<AiHistoryItemVO> rows) {
        this.rows = rows;
    }
}
