package com.ruoyi.aiedu.exception;

public enum AiEduErrorCode {
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或令牌已过期"),
    FORBIDDEN(403, "没有访问权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),

    PLAN_NOT_FOUND(2001, "套餐不存在或已下架"),
    PLAN_ACCESS_DENIED(2002, "当前套餐暂不支持该能力"),

    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_ACCESS_DENIED(3002, "订单无权限访问"),
    ORDER_AMOUNT_MISMATCH(3003, "支付金额与订单金额不一致"),
    ORDER_ALREADY_PAID(3004, "订单已支付"),

    PAY_MOCK_DISABLED(4001, "Mock 支付已关闭，请使用正式支付渠道"),
    PAY_CALLBACK_EXPIRED(4002, "回调已过期"),
    PAY_SIGN_MISMATCH(4003, "签名校验失败"),
    PAY_CHANNEL_SECRET_MISSING(4004, "渠道密钥未配置"),
    PAY_CALLBACK_REJECTED(4005, "回调来源不在白名单中"),

    CLASS_NOT_FOUND(5001, "班级不存在"),
    CLASS_ACCESS_DENIED(5002, "无权操作该班级"),
    CLASS_MEMBER_EXISTS(5003, "学生已在班级中"),

    ASSIGNMENT_NOT_FOUND(6001, "作业不存在"),
    ASSIGNMENT_ACCESS_DENIED(6002, "无权操作该作业"),

    AI_QUOTA_EXHAUSTED(7001, "本月额度已用完"),
    AI_GENERATION_FAILED(7002, "AI 生成失败，请稍后重试"),

    SNAPSHOT_FAILED(8001, "订单快照写入失败"),

    WARNING_RULE_NOT_FOUND(9001, "预警规则不存在"),
    WARNING_RULE_ACCESS_DENIED(9002, "无权操作该规则"),
    WARNING_RECORD_NOT_FOUND(9003, "预警记录不存在"),

    SEMESTER_NOT_FOUND(10001, "学期不存在"),
    SEMESTER_CONFLICT(10002, "学期时间有重叠"),
    SCHEDULE_NOT_FOUND(10003, "排课记录不存在"),
    SCHEDULE_TIME_CONFLICT(10004, "该时间段已有排课"),
    SESSION_NOT_FOUND(10005, "课时不存在"),
    SESSION_ALREADY_STARTED(10006, "课时已开始"),
    SESSION_ALREADY_ENDED(10007, "课时已结束"),
    SESSION_CLASS_MISMATCH(10008, "课时与班级不匹配"),

    ATTENDANCE_NOT_FOUND(11001, "考勤记录不存在"),
    ATTENDANCE_ALREADY_EXISTS(11002, "该学生已签到"),
    ATTENDANCE_ACCESS_DENIED(11006, "无权进行该考勤操作"),
    CONSUMPTION_NOT_FOUND(11003, "消课记录不存在"),
    CONSUMPTION_INSUFFICIENT(11004, "剩余课时不足"),
    CONSUMPTION_RESTORE_FAILED(11005, "课时恢复失败，请联系管理员"),

    NOTIFICATION_NOT_FOUND(12001, "通知不存在"),
    NOTIFICATION_ACCESS_DENIED(12002, "无权操作该通知"),
    MESSAGE_NOT_FOUND(12003, "消息不存在"),
    FEEDBACK_NOT_FOUND(12004, "反馈不存在"),
    FEEDBACK_ACCESS_DENIED(12005, "无权操作该反馈"),
    PARENT_STUDENT_EXISTS(12006, "家长学生关联已存在"),
    PARENT_NOT_FOUND(12007, "家长未关联该学生"),
    PARENT_BIND_NOT_FOUND(12008, "绑定申请不存在"),
    PARENT_BIND_NOT_PENDING(12009, "该申请已处理，请刷新后重试"),
    PARENT_BIND_PENDING(12010, "申请已提交，请等待学生或老师确认"),
    PARENT_BIND_DENIED(12011, "无权处理该绑定申请"),
    PARENT_STUDENT_NOT_FOUND(12012, "未找到该学生账号，请核对手机号");

    private final int code;
    private final String message;

    AiEduErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
