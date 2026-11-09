package com.ruoyi.aiedu.domain.dto;

/**
 * 本月三类历史记录用量统计。
 *
 * @author ruoyi
 */
public class AiMonthlyUsageDTO {

    /**
     * 本月出题记录数
     */
    private Integer questionCount;

    /**
     * 本月备课记录数
     */
    private Integer lessonCount;

    /**
     * 本月作文批改记录数
     */
    private Integer essayCount;

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public Integer getLessonCount() {
        return lessonCount;
    }

    public void setLessonCount(Integer lessonCount) {
        this.lessonCount = lessonCount;
    }

    public Integer getEssayCount() {
        return essayCount;
    }

    public void setEssayCount(Integer essayCount) {
        this.essayCount = essayCount;
    }
}
