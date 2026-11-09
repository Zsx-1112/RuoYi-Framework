package com.ruoyi.aiedu.domain.vo;

import com.ruoyi.aiedu.domain.AiSchedule;

public class AiScheduleVO extends AiSchedule {
    private String className;
    private String teacherName;
    private String semesterName;

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getSemesterName() {
        return semesterName;
    }

    public void setSemesterName(String semesterName) {
        this.semesterName = semesterName;
    }
}
