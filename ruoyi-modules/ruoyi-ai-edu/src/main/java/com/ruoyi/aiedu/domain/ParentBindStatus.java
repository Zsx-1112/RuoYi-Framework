package com.ruoyi.aiedu.domain;

/**
 * 家长—学生绑定状态。
 *
 * <p>家长自行提交申请后为 {@link #PENDING}，由学生本人或学生所在班级教师确认后变为
 * {@link #ACTIVE}；教师/管理员直接代绑时直接落为 {@link #ACTIVE}。
 * 只有 {@code ACTIVE} 关系才参与可见性判定，待确认与被拒绝的申请不能被读取任何数据。</p>
 *
 * @author ruoyi
 */
public enum ParentBindStatus {
    PENDING(0, "待确认"),
    ACTIVE(1, "已生效"),
    REJECTED(2, "已拒绝");

    private final int code;
    private final String value;

    ParentBindStatus(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
