package com.ruoyi.aiedu.domain.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.ruoyi.aiedu.domain.vo.AiEssayDetailVO;
import com.ruoyi.aiedu.domain.vo.AiEssayProblemVO;

/**
 * AI作文结果更新请求参数。
 *
 * @author ruoyi
 */
public class AiEssayUpdateDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    @Size(max = 40, message = "学生姓名长度不能超过40")
    private String name;

    @NotBlank(message = "年级不能为空")
    private String grade;

    @NotBlank(message = "作文类型不能为空")
    private String type;

    @NotNull(message = "总分不能为空")
    @Min(value = 0, message = "总分不能小于0")
    @Max(value = 100, message = "总分不能大于100")
    private Integer total;

    @NotNull(message = "评分明细不能为空")
    private AiEssayDetailVO detail;

    @NotNull(message = "问题清单不能为空")
    private List<AiEssayProblemVO> problems;

    @NotBlank(message = "亮点点评不能为空")
    @Size(max = 1000, message = "亮点点评长度不能超过1000")
    private String highlights;

    @NotBlank(message = "修改建议不能为空")
    @Size(max = 1000, message = "修改建议长度不能超过1000")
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
