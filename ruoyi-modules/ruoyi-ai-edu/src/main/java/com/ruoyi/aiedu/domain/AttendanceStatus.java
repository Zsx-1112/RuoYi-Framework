package com.ruoyi.aiedu.domain;

public enum AttendanceStatus {
    PRESENT("PRESENT", "出勤"),
    ABSENT("ABSENT", "缺勤"),
    LATE("LATE", "迟到"),
    LEAVE("LEAVE", "请假"),
    EARLY("EARLY", "早退");

    private final String code;
    private final String value;

    AttendanceStatus(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
