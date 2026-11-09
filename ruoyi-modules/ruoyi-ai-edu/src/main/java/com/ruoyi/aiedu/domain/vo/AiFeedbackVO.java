package com.ruoyi.aiedu.domain.vo;

import com.ruoyi.aiedu.domain.AiFeedback;

public class AiFeedbackVO extends AiFeedback {
    private String parentName;
    private String studentName;
    private String className;

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}
