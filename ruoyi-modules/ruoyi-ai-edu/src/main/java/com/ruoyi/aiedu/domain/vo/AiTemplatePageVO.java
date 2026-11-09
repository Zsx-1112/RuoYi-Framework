package com.ruoyi.aiedu.domain.vo;

import java.util.Collections;
import java.util.List;

public class AiTemplatePageVO {
    private Long total = 0L;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private List<AiTemplateListItemVO> rows = Collections.emptyList();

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

    public List<AiTemplateListItemVO> getRows() {
        return rows;
    }

    public void setRows(List<AiTemplateListItemVO> rows) {
        this.rows = rows;
    }
}
