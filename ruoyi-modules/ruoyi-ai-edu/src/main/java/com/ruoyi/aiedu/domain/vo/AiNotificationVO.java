package com.ruoyi.aiedu.domain.vo;

import java.util.Date;

import com.ruoyi.aiedu.domain.AiNotification;

public class AiNotificationVO extends AiNotification {
    private String className;
    private String teacherName;
    /** 教师视角：已读人数 */
    private Integer readCount;
    /** 教师视角：应读人数（在班学生 + 其家长去重） */
    private Integer receiverCount;
    /** 学生/家长视角：当前用户是否已读 */
    private Boolean readFlag;
    /** 学生/家长视角：当前用户阅读时间 */
    private Date readAt;

    public Integer getReadCount() {
        return readCount;
    }

    public void setReadCount(Integer readCount) {
        this.readCount = readCount;
    }

    public Integer getReceiverCount() {
        return receiverCount;
    }

    public void setReceiverCount(Integer receiverCount) {
        this.receiverCount = receiverCount;
    }

    public Boolean getReadFlag() {
        return readFlag;
    }

    public void setReadFlag(Boolean readFlag) {
        this.readFlag = readFlag;
    }

    public Date getReadAt() {
        return readAt;
    }

    public void setReadAt(Date readAt) {
        this.readAt = readAt;
    }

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
