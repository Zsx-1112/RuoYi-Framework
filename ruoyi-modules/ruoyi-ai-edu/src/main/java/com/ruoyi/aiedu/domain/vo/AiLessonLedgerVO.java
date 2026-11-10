package com.ruoyi.aiedu.domain.vo;

/**
 * 班级课时台账：累计购买 / 已消耗 / 剩余。
 *
 * @author ruoyi
 */
public class AiLessonLedgerVO {

    private Long classId;
    private String className;
    private Long teacherUserId;
    /** 在班学生数 */
    private long memberCount;
    /** 累计课时（购买 + 调整） */
    private long totalLessons;
    /** 已消耗课时 */
    private long usedLessons;
    /** 剩余课时 */
    private long remainLessons;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getTeacherUserId() {
        return teacherUserId;
    }

    public void setTeacherUserId(Long teacherUserId) {
        this.teacherUserId = teacherUserId;
    }

    public long getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(long memberCount) {
        this.memberCount = memberCount;
    }

    public long getTotalLessons() {
        return totalLessons;
    }

    public void setTotalLessons(long totalLessons) {
        this.totalLessons = totalLessons;
    }

    public long getUsedLessons() {
        return usedLessons;
    }

    public void setUsedLessons(long usedLessons) {
        this.usedLessons = usedLessons;
    }

    public long getRemainLessons() {
        return remainLessons;
    }

    public void setRemainLessons(long remainLessons) {
        this.remainLessons = remainLessons;
    }
}
