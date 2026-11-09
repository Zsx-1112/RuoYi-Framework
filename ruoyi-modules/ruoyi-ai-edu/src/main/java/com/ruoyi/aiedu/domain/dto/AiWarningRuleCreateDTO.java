package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 创建预警规则参数。
 *
 * @author ruoyi
 */
public class AiWarningRuleCreateDTO {

    @NotNull(message = "班级ID不能为空")
    private Long classId;

    @NotBlank(message = "规则类型不能为空")
    private String ruleType;

    @NotNull(message = "阈值不能为空")
    private Double threshold;

    private Integer consecutiveTimes;

    private String remark;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public Double getThreshold() {
        return threshold;
    }

    public void setThreshold(Double threshold) {
        this.threshold = threshold;
    }

    public Integer getConsecutiveTimes() {
        return consecutiveTimes;
    }

    public void setConsecutiveTimes(Integer consecutiveTimes) {
        this.consecutiveTimes = consecutiveTimes;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
