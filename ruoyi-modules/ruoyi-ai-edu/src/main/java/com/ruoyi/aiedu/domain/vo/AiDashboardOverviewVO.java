package com.ruoyi.aiedu.domain.vo;

import java.util.List;

/**
 * AI教育首页概览。
 *
 * @author ruoyi
 */
public class AiDashboardOverviewVO {
    private Integer questionUsage;
    private Integer lessonUsage;
    private Integer essayUsage;
    private Integer bankCount;
    private String currentPlanCode;
    private String currentPlanName;
    private Integer remainQuestion;
    private Integer remainLesson;
    private Integer remainEssay;
    private String upgradeHint;
    private String recommendedPlanCode;
    private List<String> premiumFeatureHighlights;
    private List<AiRecentVO> recents;

    public Integer getQuestionUsage() {
        return questionUsage;
    }

    public void setQuestionUsage(Integer questionUsage) {
        this.questionUsage = questionUsage;
    }

    public Integer getLessonUsage() {
        return lessonUsage;
    }

    public void setLessonUsage(Integer lessonUsage) {
        this.lessonUsage = lessonUsage;
    }

    public Integer getEssayUsage() {
        return essayUsage;
    }

    public void setEssayUsage(Integer essayUsage) {
        this.essayUsage = essayUsage;
    }

    public Integer getBankCount() {
        return bankCount;
    }

    public void setBankCount(Integer bankCount) {
        this.bankCount = bankCount;
    }

    public String getCurrentPlanCode() {
        return currentPlanCode;
    }

    public void setCurrentPlanCode(String currentPlanCode) {
        this.currentPlanCode = currentPlanCode;
    }

    public String getCurrentPlanName() {
        return currentPlanName;
    }

    public void setCurrentPlanName(String currentPlanName) {
        this.currentPlanName = currentPlanName;
    }

    public Integer getRemainQuestion() {
        return remainQuestion;
    }

    public void setRemainQuestion(Integer remainQuestion) {
        this.remainQuestion = remainQuestion;
    }

    public Integer getRemainLesson() {
        return remainLesson;
    }

    public void setRemainLesson(Integer remainLesson) {
        this.remainLesson = remainLesson;
    }

    public Integer getRemainEssay() {
        return remainEssay;
    }

    public void setRemainEssay(Integer remainEssay) {
        this.remainEssay = remainEssay;
    }

    public String getUpgradeHint() {
        return upgradeHint;
    }

    public void setUpgradeHint(String upgradeHint) {
        this.upgradeHint = upgradeHint;
    }

    public String getRecommendedPlanCode() {
        return recommendedPlanCode;
    }

    public void setRecommendedPlanCode(String recommendedPlanCode) {
        this.recommendedPlanCode = recommendedPlanCode;
    }

    public List<String> getPremiumFeatureHighlights() {
        return premiumFeatureHighlights;
    }

    public void setPremiumFeatureHighlights(List<String> premiumFeatureHighlights) {
        this.premiumFeatureHighlights = premiumFeatureHighlights;
    }

    public List<AiRecentVO> getRecents() {
        return recents;
    }

    public void setRecents(List<AiRecentVO> recents) {
        this.recents = recents;
    }
}
