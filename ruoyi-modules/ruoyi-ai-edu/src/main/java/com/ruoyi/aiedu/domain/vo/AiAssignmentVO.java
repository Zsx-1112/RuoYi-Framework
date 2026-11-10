package com.ruoyi.aiedu.domain.vo;

import java.util.Date;

/**
 * 作业视图对象。
 *
 * @author ruoyi
 */
public class AiAssignmentVO {
    private Long assignmentId;
    private Long classId;
    private String className;
    private Long teacherUserId;
    private String sourceType;
    private Long sourceId;
    private String title;
    private String description;
    private Date deadline;
    /**
     * 1进行中 2已截止 3已撤回
     */
    private Integer status;
    private String statusName;
    private Date publishTime;
    private Integer totalMembers;
    private Integer submittedCount;
    private Integer reviewedCount;
    /**
     * 来源内容（题目列表 / 教案 / 作文批改结果），仅详情接口填充。
     * <p>学生端据此渲染题目，教师端据此做客观题自动批改。</p>
     */
    private Object sourceData;

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getTeacherUserId() {
        return teacherUserId;
    }

    public void setTeacherUserId(Long teacherUserId) {
        this.teacherUserId = teacherUserId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDeadline() {
        return deadline;
    }

    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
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

    public Object getSourceData() {
        return sourceData;
    }

    public void setSourceData(Object sourceData) {
        this.sourceData = sourceData;
    }

    // -------- 学生端专属（仅 myList 端填充） --------

    /**
     * 学生自己的提交状态：0=未提交 1=已提交
     */
    private Integer submissionStatus;
    /**
     * AI 预批分数
     */
    private Integer myAiScore;
    /**
     * 教师最终评分
     */
    private Integer myFinalScore;
    /**
     * 批改状态：0=未批 1=已批 2=已批改
     */
    private Integer myReviewStatus;

    public Integer getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(Integer submissionStatus) {
        this.submissionStatus = submissionStatus;
    }

    public Integer getMyAiScore() {
        return myAiScore;
    }

    public void setMyAiScore(Integer myAiScore) {
        this.myAiScore = myAiScore;
    }

    public Integer getMyFinalScore() {
        return myFinalScore;
    }

    public void setMyFinalScore(Integer myFinalScore) {
        this.myFinalScore = myFinalScore;
    }

    public Integer getMyReviewStatus() {
        return myReviewStatus;
    }

    public void setMyReviewStatus(Integer myReviewStatus) {
        this.myReviewStatus = myReviewStatus;
    }
}
