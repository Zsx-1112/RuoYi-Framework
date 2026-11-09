package com.ruoyi.aiedu.domain.dto;

import java.util.Date;

/**
 * 混合历史记录分页查询结果行。
 *
 * @author ruoyi
 */
public class AiHistoryRowDTO {

    /**
     * 业务类型：lesson / question / essay
     */
    private String bizType;

    /**
     * 记录ID（三表各自的 record_id）
     */
    private Long recordId;

    /**
     * 年级
     */
    private String grade;

    /**
     * 学科（作文记录无学科，为 null）
     */
    private String subject;

    /**
     * 主标题（lesson:课题 / question:标题 / essay:作文类型）
     */
    private String mainTitle;

    /**
     * 副标题（lesson:风格 / question:无 / essay:学生姓名）
     */
    private String subText;

    /**
     * 指标值（lesson:分钟 / question:题数 / essay:总分）
     */
    private Integer metricValue;

    /**
     * 创建时间
     */
    private Date createTime;

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMainTitle() {
        return mainTitle;
    }

    public void setMainTitle(String mainTitle) {
        this.mainTitle = mainTitle;
    }

    public String getSubText() {
        return subText;
    }

    public void setSubText(String subText) {
        this.subText = subText;
    }

    public Integer getMetricValue() {
        return metricValue;
    }

    public void setMetricValue(Integer metricValue) {
        this.metricValue = metricValue;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
