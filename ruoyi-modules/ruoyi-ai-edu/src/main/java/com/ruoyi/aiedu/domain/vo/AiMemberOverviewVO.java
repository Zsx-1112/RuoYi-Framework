package com.ruoyi.aiedu.domain.vo;

import java.util.Date;
import java.util.List;

/**
 * 会员中心概览。
 *
 * @author ruoyi
 */
public class AiMemberOverviewVO {
    private String currentPlan;
    private String currentPlanCode;
    private Date currentPlanExpireTime;
    private String recommendedPlanCode;
    private String currentPlanSummary;
    private Integer quotaQuestion;
    private Integer quotaLesson;
    private Integer quotaEssay;
    private Integer usedQuestion;
    private Integer usedLesson;
    private Integer usedEssay;
    private Integer remainQuestion;
    private Integer remainLesson;
    private Integer remainEssay;
    private Integer bankCount;
    private List<AiPlanVO> plans;
    private List<String> orgTags;
    private List<String> rightsSummary;
    private List<String> upgradeHints;
    private List<String> scenarioTips;
    private AiOrderVO latestOrder;

    public String getCurrentPlan() {
        return currentPlan;
    }

    public void setCurrentPlan(String currentPlan) {
        this.currentPlan = currentPlan;
    }

    public String getCurrentPlanCode() {
        return currentPlanCode;
    }

    public void setCurrentPlanCode(String currentPlanCode) {
        this.currentPlanCode = currentPlanCode;
    }

    public Date getCurrentPlanExpireTime() {
        return currentPlanExpireTime;
    }

    public void setCurrentPlanExpireTime(Date currentPlanExpireTime) {
        this.currentPlanExpireTime = currentPlanExpireTime;
    }

    public String getRecommendedPlanCode() {
        return recommendedPlanCode;
    }

    public void setRecommendedPlanCode(String recommendedPlanCode) {
        this.recommendedPlanCode = recommendedPlanCode;
    }

    public String getCurrentPlanSummary() {
        return currentPlanSummary;
    }

    public void setCurrentPlanSummary(String currentPlanSummary) {
        this.currentPlanSummary = currentPlanSummary;
    }

    public Integer getQuotaQuestion() {
        return quotaQuestion;
    }

    public void setQuotaQuestion(Integer quotaQuestion) {
        this.quotaQuestion = quotaQuestion;
    }

    public Integer getQuotaLesson() {
        return quotaLesson;
    }

    public void setQuotaLesson(Integer quotaLesson) {
        this.quotaLesson = quotaLesson;
    }

    public Integer getQuotaEssay() {
        return quotaEssay;
    }

    public void setQuotaEssay(Integer quotaEssay) {
        this.quotaEssay = quotaEssay;
    }

    public Integer getUsedQuestion() {
        return usedQuestion;
    }

    public void setUsedQuestion(Integer usedQuestion) {
        this.usedQuestion = usedQuestion;
    }

    public Integer getUsedLesson() {
        return usedLesson;
    }

    public void setUsedLesson(Integer usedLesson) {
        this.usedLesson = usedLesson;
    }

    public Integer getUsedEssay() {
        return usedEssay;
    }

    public void setUsedEssay(Integer usedEssay) {
        this.usedEssay = usedEssay;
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

    public Integer getBankCount() {
        return bankCount;
    }

    public void setBankCount(Integer bankCount) {
        this.bankCount = bankCount;
    }

    public List<AiPlanVO> getPlans() {
        return plans;
    }

    public void setPlans(List<AiPlanVO> plans) {
        this.plans = plans;
    }

    public List<String> getOrgTags() {
        return orgTags;
    }

    public void setOrgTags(List<String> orgTags) {
        this.orgTags = orgTags;
    }

    public List<String> getRightsSummary() {
        return rightsSummary;
    }

    public void setRightsSummary(List<String> rightsSummary) {
        this.rightsSummary = rightsSummary;
    }

    public List<String> getUpgradeHints() {
        return upgradeHints;
    }

    public void setUpgradeHints(List<String> upgradeHints) {
        this.upgradeHints = upgradeHints;
    }

    public List<String> getScenarioTips() {
        return scenarioTips;
    }

    public void setScenarioTips(List<String> scenarioTips) {
        this.scenarioTips = scenarioTips;
    }

    public AiOrderVO getLatestOrder() {
        return latestOrder;
    }

    public void setLatestOrder(AiOrderVO latestOrder) {
        this.latestOrder = latestOrder;
    }
}
