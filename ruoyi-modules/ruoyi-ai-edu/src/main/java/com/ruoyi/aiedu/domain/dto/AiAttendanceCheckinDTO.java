package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotNull;

public class AiAttendanceCheckinDTO {
    @NotNull
    private Long sessionId;
    @NotNull
    private Long studentUserId;
    private String source = "QR";

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getStudentUserId() {
        return studentUserId;
    }

    public void setStudentUserId(Long studentUserId) {
        this.studentUserId = studentUserId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
