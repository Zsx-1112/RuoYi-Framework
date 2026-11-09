package com.ruoyi.aiedu.domain.dto;

import com.ruoyi.aiedu.domain.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AiAttendanceManualDTO {
    @NotNull
    private Long sessionId;
    @NotNull
    private Long classId;
    private List<StudentAttendanceItem> items;

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public List<StudentAttendanceItem> getItems() {
        return items;
    }

    public void setItems(List<StudentAttendanceItem> items) {
        this.items = items;
    }

    public static class StudentAttendanceItem {
        @NotNull
        private Long studentUserId;
        @NotNull
        private AttendanceStatus status;
        private String remark;

        public Long getStudentUserId() {
            return studentUserId;
        }

        public void setStudentUserId(Long studentUserId) {
            this.studentUserId = studentUserId;
        }

        public AttendanceStatus getStatus() {
            return status;
        }

        public void setStatus(AttendanceStatus status) {
            this.status = status;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }
    }
}
