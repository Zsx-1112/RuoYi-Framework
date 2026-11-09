package com.ruoyi.aiedu.domain.vo;

import java.util.List;

/**
 * 班级学情统计视图。
 *
 * <p>包含三层粒度：班级整体概览、作业维度统计、学生维度统计。
 *
 * @author ruoyi
 */
public class AiClassStatVO {
    /**
     * 班级整体概览
     */
    private Overview overview;
    /**
     * 每个作业的提交率/平均分
     */
    private List<AssignmentStat> assignmentStats;
    /**
     * 每个学生的提交数/平均分
     */
    private List<StudentStat> studentStats;
    /**
     * 近 7 天每日提交数（柱状图用）
     */
    private List<DailySubmission> recent7Days;

    public Overview getOverview() {
        return overview;
    }

    public void setOverview(Overview overview) {
        this.overview = overview;
    }

    public List<AssignmentStat> getAssignmentStats() {
        return assignmentStats;
    }

    public void setAssignmentStats(List<AssignmentStat> assignmentStats) {
        this.assignmentStats = assignmentStats;
    }

    public List<StudentStat> getStudentStats() {
        return studentStats;
    }

    public void setStudentStats(List<StudentStat> studentStats) {
        this.studentStats = studentStats;
    }

    public List<DailySubmission> getRecent7Days() {
        return recent7Days;
    }

    public void setRecent7Days(List<DailySubmission> recent7Days) {
        this.recent7Days = recent7Days;
    }

    /**
     * 班级整体概览
     */
    public static class Overview {
        private Integer memberCount;
        private Integer assignmentCount;
        private Integer activeAssignmentCount;
        private Integer submissionCount;
        private Integer reviewedCount;
        private Double submissionRate;
        private Double reviewedRate;
        private Double averageScore;

        public Integer getMemberCount() {
            return memberCount;
        }

        public void setMemberCount(Integer memberCount) {
            this.memberCount = memberCount;
        }

        public Integer getAssignmentCount() {
            return assignmentCount;
        }

        public void setAssignmentCount(Integer assignmentCount) {
            this.assignmentCount = assignmentCount;
        }

        public Integer getActiveAssignmentCount() {
            return activeAssignmentCount;
        }

        public void setActiveAssignmentCount(Integer activeAssignmentCount) {
            this.activeAssignmentCount = activeAssignmentCount;
        }

        public Integer getSubmissionCount() {
            return submissionCount;
        }

        public void setSubmissionCount(Integer submissionCount) {
            this.submissionCount = submissionCount;
        }

        public Integer getReviewedCount() {
            return reviewedCount;
        }

        public void setReviewedCount(Integer reviewedCount) {
            this.reviewedCount = reviewedCount;
        }

        public Double getSubmissionRate() {
            return submissionRate;
        }

        public void setSubmissionRate(Double submissionRate) {
            this.submissionRate = submissionRate;
        }

        public Double getReviewedRate() {
            return reviewedRate;
        }

        public void setReviewedRate(Double reviewedRate) {
            this.reviewedRate = reviewedRate;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public void setAverageScore(Double averageScore) {
            this.averageScore = averageScore;
        }
    }

    /**
     * 单次作业的统计
     */
    public static class AssignmentStat {
        private Long assignmentId;
        private String title;
        private String sourceType;
        private Integer status;
        private Integer totalMembers;
        private Integer submittedCount;
        private Integer reviewedCount;
        private Double submissionRate;
        private Double averageScore;

        public Long getAssignmentId() {
            return assignmentId;
        }

        public void setAssignmentId(Long assignmentId) {
            this.assignmentId = assignmentId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSourceType() {
            return sourceType;
        }

        public void setSourceType(String sourceType) {
            this.sourceType = sourceType;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }

        public Integer getTotalMembers() {
            return totalMembers;
        }

        public void setTotalMembers(Integer totalMembers) {
            this.totalMembers = totalMembers;
        }

        public Integer getSubmittedCount() {
            return submittedCount;
        }

        public void setSubmittedCount(Integer submittedCount) {
            this.submittedCount = submittedCount;
        }

        public Integer getReviewedCount() {
            return reviewedCount;
        }

        public void setReviewedCount(Integer reviewedCount) {
            this.reviewedCount = reviewedCount;
        }

        public Double getSubmissionRate() {
            return submissionRate;
        }

        public void setSubmissionRate(Double submissionRate) {
            this.submissionRate = submissionRate;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public void setAverageScore(Double averageScore) {
            this.averageScore = averageScore;
        }
    }

    /**
     * 单个学生的统计
     */
    public static class StudentStat {
        private Long studentUserId;
        private String nickname;
        private Integer submittedCount;
        private Integer reviewedCount;
        private Double averageScore;
        private Double submissionRate;

        public Long getStudentUserId() {
            return studentUserId;
        }

        public void setStudentUserId(Long studentUserId) {
            this.studentUserId = studentUserId;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public Integer getSubmittedCount() {
            return submittedCount;
        }

        public void setSubmittedCount(Integer submittedCount) {
            this.submittedCount = submittedCount;
        }

        public Integer getReviewedCount() {
            return reviewedCount;
        }

        public void setReviewedCount(Integer reviewedCount) {
            this.reviewedCount = reviewedCount;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public void setAverageScore(Double averageScore) {
            this.averageScore = averageScore;
        }

        public Double getSubmissionRate() {
            return submissionRate;
        }

        public void setSubmissionRate(Double submissionRate) {
            this.submissionRate = submissionRate;
        }
    }

    /**
     * 单日提交数（近 7 天）
     */
    public static class DailySubmission {
        /**
         * yyyy-MM-dd
         */
        private String date;
        private Integer count;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }
    }

    // ========== V2.2.0 学情增强 ==========

    /**
     * 知识点掌握度
     */
    private List<KnowledgeMastery> knowledgeMasteries;
    /**
     * 成绩分布
     */
    private List<ScoreDistribution> scoreDistributions;
    /**
     * 长期趋势（日粒度）
     */
    private List<TrendPoint> trendPoints;

    public List<KnowledgeMastery> getKnowledgeMasteries() {
        return knowledgeMasteries;
    }

    public void setKnowledgeMasteries(List<KnowledgeMastery> knowledgeMasteries) {
        this.knowledgeMasteries = knowledgeMasteries;
    }

    public List<ScoreDistribution> getScoreDistributions() {
        return scoreDistributions;
    }

    public void setScoreDistributions(List<ScoreDistribution> scoreDistributions) {
        this.scoreDistributions = scoreDistributions;
    }

    public List<TrendPoint> getTrendPoints() {
        return trendPoints;
    }

    public void setTrendPoints(List<TrendPoint> trendPoints) {
        this.trendPoints = trendPoints;
    }

    /**
     * 知识点掌握度
     */
    public static class KnowledgeMastery {
        private String knowledgePoint;
        private Double correctRate;
        private Integer totalQuestions;
        private String difficulty;

        public String getKnowledgePoint() {
            return knowledgePoint;
        }

        public void setKnowledgePoint(String knowledgePoint) {
            this.knowledgePoint = knowledgePoint;
        }

        public Double getCorrectRate() {
            return correctRate;
        }

        public void setCorrectRate(Double correctRate) {
            this.correctRate = correctRate;
        }

        public Integer getTotalQuestions() {
            return totalQuestions;
        }

        public void setTotalQuestions(Integer totalQuestions) {
            this.totalQuestions = totalQuestions;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }
    }

    /**
     * 成绩分布
     */
    public static class ScoreDistribution {
        private String range;
        private Integer count;
        private Double percentage;

        public String getRange() {
            return range;
        }

        public void setRange(String range) {
            this.range = range;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }

        public Double getPercentage() {
            return percentage;
        }

        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }
    }

    /**
     * 长期趋势点
     */
    public static class TrendPoint {
        /**
         * yyyy-MM-dd
         */
        private String date;
        private Double averageScore;
        private Integer submissionCount;

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public Double getAverageScore() {
            return averageScore;
        }

        public void setAverageScore(Double averageScore) {
            this.averageScore = averageScore;
        }

        public Integer getSubmissionCount() {
            return submissionCount;
        }

        public void setSubmissionCount(Integer submissionCount) {
            this.submissionCount = submissionCount;
        }
    }
}
