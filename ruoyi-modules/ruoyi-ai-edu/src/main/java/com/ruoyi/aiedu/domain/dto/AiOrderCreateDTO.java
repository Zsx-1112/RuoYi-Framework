package com.ruoyi.aiedu.domain.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * AI 订单创建参数。
 *
 * @author ruoyi
 */
public class AiOrderCreateDTO {
    @NotBlank(message = "套餐编码不能为空")
    private String planCode;

    private String sourceScene;

    private String returnPath;

    private String payChannel;

    public String getPayChannel() {
        return payChannel;
    }

    public void setPayChannel(String payChannel) {
        this.payChannel = payChannel;
    }

    public String getPlanCode() {
        return planCode;
    }

    public void setPlanCode(String planCode) {
        this.planCode = planCode;
    }

    public String getSourceScene() {
        return sourceScene;
    }

    public void setSourceScene(String sourceScene) {
        this.sourceScene = sourceScene;
    }

    public String getReturnPath() {
        return returnPath;
    }

    public void setReturnPath(String returnPath) {
        this.returnPath = returnPath;
    }
}
