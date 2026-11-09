package com.ruoyi.aiedu.domain.vo;

import java.util.List;

public class AiSessionAttendanceVO {
    private Long sessionId;
    private Integer presentCount;
    private Integer absentCount;
    private Integer lateCount;
    private Integer leaveCount;
    private Integer earlyCount;
    private List<AiAttendanceVO> records;

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getPresentCount() {
        return presentCount;
    }

    public void setPresentCount(Integer presentCount) {
        this.presentCount = presentCount;
    }

    public Integer getAbsentCount() {
        return absentCount;
    }

    public void setAbsentCount(Integer absentCount) {
        this.absentCount = absentCount;
    }

    public Integer getLateCount() {
        return lateCount;
    }

    public void setLateCount(Integer lateCount) {
        this.lateCount = lateCount;
    }

    public Integer getLeaveCount() {
        return leaveCount;
    }

    public void setLeaveCount(Integer leaveCount) {
        this.leaveCount = leaveCount;
    }

    public Integer getEarlyCount() {
        return earlyCount;
    }

    public void setEarlyCount(Integer earlyCount) {
        this.earlyCount = earlyCount;
    }

    public List<AiAttendanceVO> getRecords() {
        return records;
    }

    public void setRecords(List<AiAttendanceVO> records) {
        this.records = records;
    }
}
