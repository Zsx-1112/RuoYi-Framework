package com.ruoyi.aiedu.domain.vo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 按日汇总的营收报表行。
 *
 * <p>口径：</p>
 * <ul>
 *   <li>{@code orderCount}：当日创建订单数（含未支付）；</li>
 *   <li>{@code paidCount / paidAmount}：当日支付成功的订单数与金额（含后续退款的订单）；</li>
 *   <li>{@code refundCount / refundAmount}：当日退款成功的笔数与金额；</li>
 *   <li>{@code netAmount = paidAmount - refundAmount}，即当日净收入。</li>
 * </ul>
 *
 * @author ruoyi
 */
public class AiDailyReportVO {

    private LocalDate bizDate;
    private long orderCount;
    private long paidCount;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private long refundCount;
    private BigDecimal refundAmount = BigDecimal.ZERO;
    private BigDecimal netAmount = BigDecimal.ZERO;
    /** 当日支付成功的课时包订单数 */
    private long lessonPackageCount;
    /** 当日支付成功入账的课时数 */
    private long lessonPackageLessons;

    public LocalDate getBizDate() {
        return bizDate;
    }

    public void setBizDate(LocalDate bizDate) {
        this.bizDate = bizDate;
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long orderCount) {
        this.orderCount = orderCount;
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

    public long getLessonPackageCount() {
        return lessonPackageCount;
    }

    public void setLessonPackageCount(long lessonPackageCount) {
        this.lessonPackageCount = lessonPackageCount;
    }

    public long getLessonPackageLessons() {
        return lessonPackageLessons;
    }

    public void setLessonPackageLessons(long lessonPackageLessons) {
        this.lessonPackageLessons = lessonPackageLessons;
    }
}
