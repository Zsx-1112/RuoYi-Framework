package com.ruoyi.aiedu.domain;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员订单退款流水。
 *
 * <p>退款是资金动作，必须有独立流水：既用于幂等（一单只允许一笔全额退款），
 * 也用于渠道对账（本地退款单号 ↔ 渠道退款单号）。</p>
 *
 * @author ruoyi
 */
public class AiRefundRecord {

    /** 退款处理中（已提交渠道，等待渠道结果） */
    public static final String STATUS_PROCESSING = "PROCESSING";
    /** 退款成功 */
    public static final String STATUS_SUCCESS = "SUCCESS";
    /** 退款失败（渠道拒绝或调用异常，订单保持已支付） */
    public static final String STATUS_FAILED = "FAILED";

    /** 后台管理员发起 */
    public static final String SOURCE_ADMIN = "ADMIN";
    /** 渠道侧推送的退款/关单回调 */
    public static final String SOURCE_CHANNEL = "CHANNEL";

    private Long refundId;
    private String refundNo;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String channelCode;
    private String channelRefundNo;
    private BigDecimal refundAmount;
    private String refundStatus;
    private String refundSource;
    private String reason;
    private String operator;
    private String createBy;
    private Date createTime;
    private String updateBy;
    private Date updateTime;

    public Long getRefundId() {
        return refundId;
    }

    public void setRefundId(Long refundId) {
        this.refundId = refundId;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public String getChannelRefundNo() {
        return channelRefundNo;
    }

    public void setChannelRefundNo(String channelRefundNo) {
        this.channelRefundNo = channelRefundNo;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(String refundStatus) {
        this.refundStatus = refundStatus;
    }

    public String getRefundSource() {
        return refundSource;
    }

    public void setRefundSource(String refundSource) {
        this.refundSource = refundSource;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
