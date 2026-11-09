package com.ruoyi.aiedu.domain.vo;

import java.util.List;

import com.ruoyi.aiedu.domain.AiConsumption;

public class AiStudentConsumptionVO {
    private Long studentUserId;
    private String studentName;
    private Integer totalLessons;
    private Integer usedLessons;
    private Integer remainLessons;
    private List<AiConsumption> records;

    public Long getStudentUserId() {
        return studentUserId;
    }

    public void setStudentUserId(Long studentUserId) {
        this.studentUserId = studentUserId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Integer getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(Integer totalLessons) {
        this.totalLessons = totalLessons;
    }

    public Integer getUsedLessons() {
        return usedLessons;
    }

    public void setUsedLessons(Integer usedLessons) {
        this.usedLessons = usedLessons;
    }

    public Integer getRemainLessons() {
        return remainLessons;
    }

    public void setRemainLessons(Integer remainLessons) {
        this.remainLessons = remainLessons;
    }

    public List<AiConsumption> getRecords() {
        return records;
    }

    public void setRecords(List<AiConsumption> records) {
        this.records = records;
    }
}
