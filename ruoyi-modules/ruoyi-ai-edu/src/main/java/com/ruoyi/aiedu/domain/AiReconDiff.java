package com.ruoyi.aiedu.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 订单对账差异。
 *
 * <p>对账只做“发现”，不做自动修正：每类差异都指向一笔具体订单/流水，
 * 由运营确认后人工处理，避免脚本把真实资金动作改坏。</p>
 *
 * @author ruoyi
 */
public class AiReconDiff {

    /** 待处理 */
    public static final String STATUS_OPEN = "OPEN";
    /** 已忽略（人工确认为正常差异） */
    public static final String STATUS_IGNORED = "IGNORED";

    /** 订单已支付，但没有对应的成功支付流水 */
    public static final String TYPE_ORDER_NO_PAYMENT = "ORDER_NO_PAYMENT";
    /** 有成功支付流水，但订单不存在或不是已支付/已退款状态 */
    public static final String TYPE_PAYMENT_NO_ORDER = "PAYMENT_NO_ORDER";
    /** 支付流水金额与订单金额不一致 */
    public static final String TYPE_PAYMENT_AMOUNT_MISMATCH = "PAYMENT_AMOUNT_MISMATCH";
    /** 订单已退款，但没有对应的成功退款流水 */
    public static final String TYPE_ORDER_NO_REFUND = "ORDER_NO_REFUND";
    /** 有成功退款流水，但订单不存在或不是已退款状态 */
    public static final String TYPE_REFUND_NO_ORDER = "REFUND_NO_ORDER";
    /** 退款流水金额与订单金额不一致 */
    public static final String TYPE_REFUND_AMOUNT_MISMATCH = "REFUND_AMOUNT_MISMATCH";

    private Long diffId;
    /** 对账业务日期 */
    private LocalDate bizDate;
    private String diffType;
    private String orderNo;
    private String refundNo;
    /** 订单侧金额 */
    private BigDecimal orderAmount;
    /** 流水侧金额 */
    private BigDecimal flowAmount;
    private String detail;
    private String status;
    private String createBy;
    private java.util.Date createTime;
    private String updateBy;
    private java.util.Date updateTime;

    public Long getDiffId() {
        return diffId;
    }

    public void setDiffId(Long diffId) {
        this.diffId = diffId;
    }

    public LocalDate getBizDate() {
        return bizDate;
    }

    public void setBizDate(LocalDate bizDate) {
        this.bizDate = bizDate;
    }

    public String getDiffType() {
        return diffType;
    }

    public void setDiffType(String diffType) {
        this.diffType = diffType;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getRefundNo() {
        return refundNo;
    }

    public void setRefundNo(String refundNo) {
        this.refundNo = refundNo;
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }

    public BigDecimal getFlowAmount() {
        return flowAmount;
    }

    public void setFlowAmount(BigDecimal flowAmount) {
        this.flowAmount = flowAmount;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public java.util.Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(java.util.Date updateTime) {
        this.updateTime = updateTime;
    }
}
