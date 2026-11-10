package com.ruoyi.aiedu.domain;

import java.util.List;

import com.ruoyi.aiedu.domain.vo.AiEssayProblemVO;

/**
 * 模型返回的作文评分草稿（rubric）。
 *
 * <p>仅用于解析 AI 返回的 JSON；校验与归一化后才会写入
 * {@link com.ruoyi.aiedu.domain.vo.AiEssayResultVO}。</p>
 *
 * @author ruoyi
 */
public class AiEssayRubric {
    /**
     * 内容与主题得分（满分 40）。
     */
    private Integer content;
    /**
     * 语言表达得分（满分 40）。
     */
    private Integer language;
    /**
     * 结构布局得分（满分 20）。
     */
    private Integer structure;
    private String highlights;
    private String suggestion;
    private List<AiEssayProblemVO> problems;

    public Integer getContent() {
        return content;
    }

    public void setContent(Integer content) {
        this.content = content;
    }

    public Integer getLanguage() {
        return language;
    }

    public void setLanguage(Integer language) {
        this.language = language;
    }

    public Integer getStructure() {
        return structure;
    }

    public void setStructure(Integer structure) {
        this.structure = structure;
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

    public List<AiEssayProblemVO> getProblems() {
        return problems;
    }

    public void setProblems(List<AiEssayProblemVO> problems) {
        this.problems = problems;
    }
}
