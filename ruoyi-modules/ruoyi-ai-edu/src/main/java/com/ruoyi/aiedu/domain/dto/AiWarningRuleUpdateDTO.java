package com.ruoyi.aiedu.domain.dto;

/**
 * 更新预警规则参数。
 *
 * @author ruoyi
 */
public class AiWarningRuleUpdateDTO {

    private Double threshold;
    private Integer consecutiveTimes;
    private String remark;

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
