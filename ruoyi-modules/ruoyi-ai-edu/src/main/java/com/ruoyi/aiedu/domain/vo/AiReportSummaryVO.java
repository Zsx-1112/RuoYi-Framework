package com.ruoyi.aiedu.domain.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 运营报表汇总：区间合计 + 每日明细 + 渠道拆分。
 *
 * @author ruoyi
 */
public class AiReportSummaryVO {

    private LocalDate startDate;
    private LocalDate endDate;
    private long orderCount;
    private long paidCount;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private long refundCount;
    private BigDecimal refundAmount = BigDecimal.ZERO;
    private BigDecimal netAmount = BigDecimal.ZERO;
    private long lessonPackageCount;
    private long lessonPackageLessons;
    /** 退款率 = 退款笔数 / 支付笔数 */
    private BigDecimal refundRate = BigDecimal.ZERO;
    private List<AiDailyReportVO> daily = new ArrayList<>();
    private List<AiChannelReportVO> channels = new ArrayList<>();

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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

    public BigDecimal getRefundRate() {
        return refundRate;
    }

    public void setRefundRate(BigDecimal refundRate) {
        this.refundRate = refundRate;
    }

    public List<AiDailyReportVO> getDaily() {
        return daily;
    }

    public void setDaily(List<AiDailyReportVO> daily) {
        this.daily = daily;
    }

    public List<AiChannelReportVO> getChannels() {
        return channels;
    }

    public void setChannels(List<AiChannelReportVO> channels) {
        this.channels = channels;
    }
}
