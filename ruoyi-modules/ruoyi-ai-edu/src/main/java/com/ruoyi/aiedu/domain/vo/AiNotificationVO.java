package com.ruoyi.aiedu.domain.vo;

import com.ruoyi.aiedu.domain.AiNotification;

public class AiNotificationVO extends AiNotification {
    private String className;
    private String teacherName;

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
}
