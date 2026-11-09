package com.ruoyi.aiedu.constant;

/**
 * 预警规则类型常量（与 ai_edu_warning_rule.rule_type 取值一致）。
 *
 * @author ruoyi
 */
public final class AiWarningRuleType {

    /**
     * 提交率偏低
     */
    public static final String SUBMISSION_RATE = "SUBMISSION_RATE";

    /**
     * 成绩低于阈值
     */
    public static final String SCORE_LOW = "SCORE_LOW";

    /**
     * 成绩持续下降
     */
    public static final String SCORE_DROP = "SCORE_DROP";

    /**
     * 连续缺交作业
     */
    public static final String MISS_DEADLINE = "MISS_DEADLINE";

    private AiWarningRuleType() {
    }
}
