package com.ruoyi.aiedu.domain.vo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一下单返回的支付参数。
 *
 * <p>前端按 {@code payMode} 决定如何唤起支付：</p>
 * <ul>
 *   <li>{@code MOCK}：开发环境模拟支付，直接调用 mockPay</li>
 *   <li>{@code REDIRECT}：跳转 {@code payUrl} 完成支付</li>
 *   <li>{@code QRCODE}：把 {@code payUrl} 渲染成二维码</li>
 *   <li>{@code PREPAY}：把 {@code extra} 交给微信小程序 wx.requestPayment</li>
 * </ul>
 *
 * @author ruoyi
 */
public class AiPayOrderVO {
    private String orderNo;
    private String planName;
    private BigDecimal amount;
    private String channelCode;
    private String channelName;
    private String payMode;
    private String payUrl;
    private Map<String, String> extra = new LinkedHashMap<>();
    private Date expireTime;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public String getPayMode() {
        return payMode;
    }

    public void setPayMode(String payMode) {
        this.payMode = payMode;
    }

    public String getPayUrl() {
        return payUrl;
    }

    public void setPayUrl(String payUrl) {
        this.payUrl = payUrl;
    }

    public Map<String, String> getExtra() {
        return extra;
    }

    public void setExtra(Map<String, String> extra) {
        this.extra = extra;
    }

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }
}
