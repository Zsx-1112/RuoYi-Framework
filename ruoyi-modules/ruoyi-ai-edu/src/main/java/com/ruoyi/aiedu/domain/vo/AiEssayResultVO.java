package com.ruoyi.aiedu.domain.vo;

import java.util.List;

/**
 * AI作文批改结果。
 *
 * @author ruoyi
 */
public class AiEssayResultVO {
    private Long recordId;
    private String name;
    private String grade;
    private String type;
    private Integer total;
    private AiEssayDetailVO detail;
    private List<AiEssayProblemVO> problems;
    private String highlights;
    private String suggestion;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public AiEssayDetailVO getDetail() {
        return detail;
    }

    public void setDetail(AiEssayDetailVO detail) {
        this.detail = detail;
    }

    public List<AiEssayProblemVO> getProblems() {
        return problems;
    }

    public void setProblems(List<AiEssayProblemVO> problems) {
        this.problems = problems;
    }

    public String getHighlights() {
        return highlights;
    }

    public void setHighlights(String highlights) {
        this.highlights = highlights;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}
