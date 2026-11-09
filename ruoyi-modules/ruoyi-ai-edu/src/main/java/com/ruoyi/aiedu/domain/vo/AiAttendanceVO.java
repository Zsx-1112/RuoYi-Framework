package com.ruoyi.aiedu.domain.vo;

import com.ruoyi.aiedu.domain.AiAttendance;

public class AiAttendanceVO extends AiAttendance {
    private String studentName;
    private String studentNo;

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }
}
