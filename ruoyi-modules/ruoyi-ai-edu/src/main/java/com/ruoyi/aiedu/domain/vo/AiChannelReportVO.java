package com.ruoyi.aiedu.domain.vo;

import java.math.BigDecimal;

/**
 * 支付渠道营收汇总。
 *
 * @author ruoyi
 */
public class AiChannelReportVO {

    private String channelCode;
    private long paidCount;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private long refundCount;
    private BigDecimal refundAmount = BigDecimal.ZERO;
    private BigDecimal netAmount = BigDecimal.ZERO;

    public String getChannelCode() {
        return channelCode;
    }

    public void setChannelCode(String channelCode) {
        this.channelCode = channelCode;
    }

    public long getPaidCount() {
        return paidCount;
    }

    public void setPaidCount(long paidCount) {
        this.paidCount = paidCount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public long getRefundCount() {
        return refundCount;
    }

    public void setRefundCount(long refundCount) {
        this.refundCount = refundCount;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }
}
