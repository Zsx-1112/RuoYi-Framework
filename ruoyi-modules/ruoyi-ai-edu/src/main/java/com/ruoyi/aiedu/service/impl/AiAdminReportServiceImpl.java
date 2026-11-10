package com.ruoyi.aiedu.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiExportFile;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderItemType;
import com.ruoyi.aiedu.domain.AiOrderStatus;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiReconDiff;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.domain.vo.AiChannelReportVO;
import com.ruoyi.aiedu.domain.vo.AiDailyReportVO;
import com.ruoyi.aiedu.domain.vo.AiLessonLedgerVO;
import com.ruoyi.aiedu.domain.vo.AiReportSummaryVO;
import com.ruoyi.aiedu.mapper.AiReportMapper;
import com.ruoyi.aiedu.service.IAiAdminReportService;
import com.ruoyi.aiedu.util.AiXlsxWriter;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * 运营报表与订单对账实现。
 *
 * <p>对账口径：</p>
 * <ul>
 *   <li>订单侧：当日 {@code paid_time} 落在区间内且 {@code pay_status in (PAID, REFUNDED)}；</li>
 *   <li>支付侧：当日成功的 {@code ai_edu_payment_record}；</li>
 *   <li>退款侧：当日成功的 {@code ai_edu_refund_record}（成功时间取 {@code update_time}，缺失回退 {@code create_time}）；</li>
 *   <li>差异只落表，不自动改单——资金动作必须由人工确认。</li>
 * </ul>
 *
 * @author ruoyi
 */
@Service
public class AiAdminReportServiceImpl implements IAiAdminReportService {

    private static final Logger log = LoggerFactory.getLogger(AiAdminReportServiceImpl.class);

    private static final int DEFAULT_DAYS = 30;
    private static final int MAX_DAYS = 366;
    private static final int RATE_SCALE = 4;

    private final AiReportMapper reportMapper;

    public AiAdminReportServiceImpl(AiReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    @Override
    public AiReportSummaryVO summary(LocalDate startDate, LocalDate endDate) {
        LocalDate[] range = normalizeRange(startDate, endDate);
        LocalDate start = range[0];
        LocalDate end = range[1];
        Date from = startOf(start);
        Date to = startOf(end.plusDays(1));

        Map<LocalDate, AiDailyReportVO> daily = new TreeMap<>();
        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
            AiDailyReportVO row = new AiDailyReportVO();
            row.setBizDate(day);
            daily.put(day, row);
        }
        for (AiDailyReportVO src : safe(reportMapper.selectDailyCreated(from, to))) {
            AiDailyReportVO row = daily.get(src.getBizDate());
            if (row != null) {
                row.setOrderCount(src.getOrderCount());
            }
        }
        for (AiDailyReportVO src : safe(reportMapper.selectDailyPaid(from, to))) {
            AiDailyReportVO row = daily.get(src.getBizDate());
            if (row != null) {
                row.setPaidCount(src.getPaidCount());
                row.setPaidAmount(nz(src.getPaidAmount()));
                row.setLessonPackageCount(src.getLessonPackageCount());
                row.setLessonPackageLessons(src.getLessonPackageLessons());
            }
        }
        for (AiDailyReportVO src : safe(reportMapper.selectDailyRefund(from, to))) {
            AiDailyReportVO row = daily.get(src.getBizDate());
            if (row != null) {
                row.setRefundCount(src.getRefundCount());
                row.setRefundAmount(nz(src.getRefundAmount()));
            }
        }

        AiReportSummaryVO summary = new AiReportSummaryVO();
        summary.setStartDate(start);
        summary.setEndDate(end);
        for (AiDailyReportVO row : daily.values()) {
            row.setNetAmount(nz(row.getPaidAmount()).subtract(nz(row.getRefundAmount())));
            summary.setOrderCount(summary.getOrderCount() + row.getOrderCount());
            summary.setPaidCount(summary.getPaidCount() + row.getPaidCount());
            summary.setPaidAmount(nz(summary.getPaidAmount()).add(nz(row.getPaidAmount())));
            summary.setRefundCount(summary.getRefundCount() + row.getRefundCount());
            summary.setRefundAmount(nz(summary.getRefundAmount()).add(nz(row.getRefundAmount())));
            summary.setLessonPackageCount(summary.getLessonPackageCount() + row.getLessonPackageCount());
            summary.setLessonPackageLessons(summary.getLessonPackageLessons() + row.getLessonPackageLessons());
        }
        summary.setNetAmount(summary.getPaidAmount().subtract(summary.getRefundAmount()));
        summary.setRefundRate(rate(summary.getRefundCount(), summary.getPaidCount()));
        summary.setDaily(new ArrayList<>(daily.values()));
        summary.setChannels(buildChannels(from, to));
        return summary;
    }

    @Override
    public List<AiLessonLedgerVO> lessonLedger() {
        return safe(reportMapper.selectLessonLedger());
    }

    @Override
    public List<AiReconDiff> listDiffs(LocalDate bizDate, String status) {
        return safe(reportMapper.selectReconDiffs(bizDate == null ? LocalDate.now() : bizDate, status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int runReconcile(LocalDate bizDate, String operator) {
        LocalDate day = bizDate == null ? LocalDate.now().minusDays(1) : bizDate;
        Date from = startOf(day);
        Date to = startOf(day.plusDays(1));

        List<AiOrder> paidOrders = safe(reportMapper.selectPaidOrders(from, to));
        List<AiPaymentRecord> payments = safe(reportMapper.selectSuccessPayments(from, to));
        List<AiRefundRecord> refunds = safe(reportMapper.selectSuccessRefunds(from, to));

        Map<String, AiOrder> orderIndex = new HashMap<>();
        for (AiOrder order : paidOrders) {
            orderIndex.put(order.getOrderNo(), order);
        }
        // 跨日退款/支付：按订单号补齐当日之外的订单，避免误报“找不到订单”
        Set<String> missing = new LinkedHashSet<>();
        for (AiPaymentRecord payment : payments) {
            if (!orderIndex.containsKey(payment.getOrderNo())) {
                missing.add(payment.getOrderNo());
            }
        }
        for (AiRefundRecord refund : refunds) {
            if (!orderIndex.containsKey(refund.getOrderNo())) {
                missing.add(refund.getOrderNo());
            }
        }
        if (!missing.isEmpty()) {
            for (AiOrder order : safe(reportMapper.selectOrdersByOrderNos(new ArrayList<>(missing)))) {
                orderIndex.put(order.getOrderNo(), order);
            }
        }

        Map<String, BigDecimal> paySum = sumByOrder(payments);
        Map<String, BigDecimal> refundSum = new HashMap<>();
        for (AiRefundRecord refund : refunds) {
            refundSum.merge(refund.getOrderNo(), nz(refund.getRefundAmount()), BigDecimal::add);
        }

        List<AiReconDiff> diffs = new ArrayList<>();
        for (AiOrder order : paidOrders) {
            BigDecimal flow = paySum.get(order.getOrderNo());
            if (flow == null) {
                diffs.add(diff(day, AiReconDiff.TYPE_ORDER_NO_PAYMENT, order.getOrderNo(), null,
                        order.getAmount(), null, "订单已支付但缺少成功支付流水", operator));
            } else if (!sameAmount(flow, order.getAmount())) {
                diffs.add(diff(day, AiReconDiff.TYPE_PAYMENT_AMOUNT_MISMATCH, order.getOrderNo(), null,
                        order.getAmount(), flow, "支付流水合计与订单金额不一致", operator));
            }
            if (AiOrderStatus.PAY_REFUNDED.equals(order.getPayStatus())) {
                BigDecimal refunded = refundSum.get(order.getOrderNo());
                if (refunded == null) {
                    diffs.add(diff(day, AiReconDiff.TYPE_ORDER_NO_REFUND, order.getOrderNo(), null,
                            order.getAmount(), null, "订单已退款但缺少成功退款流水", operator));
                } else if (!sameAmount(refunded, order.getAmount())) {
                    diffs.add(diff(day, AiReconDiff.TYPE_REFUND_AMOUNT_MISMATCH, order.getOrderNo(), null,
                            order.getAmount(), refunded, "退款流水金额与订单金额不一致", operator));
                }
            }
        }
        for (AiPaymentRecord payment : payments) {
            AiOrder order = orderIndex.get(payment.getOrderNo());
            if (order == null || !isPaidStatus(order.getPayStatus())) {
                diffs.add(diff(day, AiReconDiff.TYPE_PAYMENT_NO_ORDER, payment.getOrderNo(), null,
                        order == null ? null : order.getAmount(), payment.getPayAmount(),
                        order == null ? "支付流水找不到对应订单"
                                : "支付流水对应订单状态为 " + order.getPayStatus(), operator));
            }
        }
        Set<String> sameDayPaid = new LinkedHashSet<>();
        for (AiOrder order : paidOrders) {
            sameDayPaid.add(order.getOrderNo());
        }
        for (AiRefundRecord refund : refunds) {
            AiOrder order = orderIndex.get(refund.getOrderNo());
            if (order == null || !AiOrderStatus.PAY_REFUNDED.equals(order.getPayStatus())) {
                diffs.add(diff(day, AiReconDiff.TYPE_REFUND_NO_ORDER, refund.getOrderNo(), refund.getRefundNo(),
                        order == null ? null : order.getAmount(), refund.getRefundAmount(),
                        order == null ? "退款流水找不到对应订单"
                                : "退款流水对应订单状态为 " + order.getPayStatus(), operator));
            } else if (!sameDayPaid.contains(refund.getOrderNo())
                    && !sameAmount(refund.getRefundAmount(), order.getAmount())) {
                // 跨日退款：当日没有订单记录，金额校验在这里补上，避免重复上报同日差异
                diffs.add(diff(day, AiReconDiff.TYPE_REFUND_AMOUNT_MISMATCH, refund.getOrderNo(), refund.getRefundNo(),
                        order.getAmount(), refund.getRefundAmount(), "退款流水金额与订单金额不一致", operator));
            }
        }

        reportMapper.deleteReconDiffByDate(day);
        for (AiReconDiff diff : diffs) {
            reportMapper.insertReconDiff(diff);
        }
        log.warn("订单对账完成 date={} paidOrders={} payments={} refunds={} diffs={}",
                day, paidOrders.size(), payments.size(), refunds.size(), diffs.size());
        return diffs.size();
    }

    @Override
    public int ignoreDiff(Long diffId, String operator) {
        if (diffId == null) {
            throw new ServiceException("差异ID不能为空");
        }
        return reportMapper.ignoreReconDiff(diffId, operator, DateUtils.getNowDate());
    }

    @Override
    public AiExportFile exportOrders(LocalDate startDate, LocalDate endDate, String channel) {
        LocalDate[] range = normalizeRange(startDate, endDate);
        List<AiOrder> orders = safe(reportMapper.selectPaidOrders(startOf(range[0]),
                startOf(range[1].plusDays(1))));
        if (StringUtils.isNotEmpty(channel)) {
            orders = orders.stream()
                    .filter(order -> channel.equalsIgnoreCase(order.getPayChannel()))
                    .toList();
        }
        Map<String, BigDecimal> refunds = new HashMap<>();
        if (!orders.isEmpty()) {
            List<String> orderNos = orders.stream().map(AiOrder::getOrderNo).toList();
            for (AiRefundRecord refund : safe(reportMapper.selectRefundsByOrderNos(orderNos))) {
                refunds.merge(refund.getOrderNo(), nz(refund.getRefundAmount()), BigDecimal::add);
            }
        }

        List<List<Object>> rows = new ArrayList<>();
        for (AiOrder order : orders) {
            List<Object> row = new ArrayList<>();
            row.add(order.getOrderNo());
            row.add(AiOrderItemType.isLessonPackage(order.getItemType()) ? "课时包" : "会员套餐");
            row.add(order.getLessonCount() == null ? 0 : order.getLessonCount());
            row.add(nz(order.getAmount()));
            row.add(refunds.getOrDefault(order.getOrderNo(), BigDecimal.ZERO));
            row.add(order.getPayStatus());
            row.add(StringUtils.isEmpty(order.getPayChannel()) ? "" : order.getPayChannel());
            row.add(order.getPaidTime());
            rows.add(row);
        }
        byte[] content = AiXlsxWriter.write("订单流水",
                List.of("订单号", "商品类型", "课时数", "订单金额", "退款金额", "支付状态", "支付渠道", "支付时间"),
                rows);
        String fileName = "订单流水_" + range[0] + "_" + range[1] + ".xlsx";
        return new AiExportFile(fileName, AiXlsxWriter.CONTENT_TYPE, content);
    }

    @Override
    public AiExportFile exportDiffs(LocalDate bizDate) {
        LocalDate day = bizDate == null ? LocalDate.now().minusDays(1) : bizDate;
        List<List<Object>> rows = new ArrayList<>();
        for (AiReconDiff diff : listDiffs(day, null)) {
            List<Object> row = new ArrayList<>();
            row.add(diffTypeName(diff.getDiffType()));
            row.add(StringUtils.isEmpty(diff.getOrderNo()) ? "" : diff.getOrderNo());
            row.add(StringUtils.isEmpty(diff.getRefundNo()) ? "" : diff.getRefundNo());
            row.add(diff.getOrderAmount());
            row.add(diff.getFlowAmount());
            row.add(StringUtils.isEmpty(diff.getDetail()) ? "" : diff.getDetail());
            row.add(AiReconDiff.STATUS_IGNORED.equals(diff.getStatus()) ? "已忽略" : "待处理");
            row.add(diff.getCreateTime());
            rows.add(row);
        }
        byte[] content = AiXlsxWriter.write("对账差异",
                List.of("差异类型", "订单号", "退款单号", "订单金额", "流水金额", "说明", "状态", "发现时间"),
                rows);
        return new AiExportFile("对账差异_" + day + ".xlsx", AiXlsxWriter.CONTENT_TYPE, content);
    }

    /**
     * 合并支付与退款，按渠道输出净额；只出现在退款侧的渠道也会保留。
     */
    private List<AiChannelReportVO> buildChannels(Date from, Date to) {
        Map<String, AiChannelReportVO> channels = new LinkedHashMap<>();
        for (AiChannelReportVO src : safe(reportMapper.selectChannelPaid(from, to))) {
            AiChannelReportVO vo = channel(channels, src.getChannelCode());
            vo.setPaidCount(src.getPaidCount());
            vo.setPaidAmount(nz(src.getPaidAmount()));
        }
        for (AiChannelReportVO src : safe(reportMapper.selectChannelRefund(from, to))) {
            AiChannelReportVO vo = channel(channels, src.getChannelCode());
            vo.setRefundCount(src.getRefundCount());
            vo.setRefundAmount(nz(src.getRefundAmount()));
        }
        channels.values().forEach(vo -> vo.setNetAmount(nz(vo.getPaidAmount()).subtract(nz(vo.getRefundAmount()))));
        return channels.values().stream()
                .sorted(Comparator.comparing(AiChannelReportVO::getPaidAmount).reversed())
                .toList();
    }

    private AiChannelReportVO channel(Map<String, AiChannelReportVO> channels, String code) {
        String key = StringUtils.isEmpty(code) ? "" : code;
        return channels.computeIfAbsent(key, k -> {
            AiChannelReportVO vo = new AiChannelReportVO();
            vo.setChannelCode(k);
            return vo;
        });
    }

    private Map<String, BigDecimal> sumByOrder(List<AiPaymentRecord> payments) {
        Map<String, BigDecimal> result = new HashMap<>();
        for (AiPaymentRecord payment : payments) {
            result.merge(payment.getOrderNo(), nz(payment.getPayAmount()), BigDecimal::add);
        }
        return result;
    }

    private AiReconDiff diff(LocalDate day, String type, String orderNo, String refundNo,
                             BigDecimal orderAmount, BigDecimal flowAmount, String detail, String operator) {
        AiReconDiff diff = new AiReconDiff();
        diff.setBizDate(day);
        diff.setDiffType(type);
        diff.setOrderNo(orderNo);
        diff.setRefundNo(refundNo);
        diff.setOrderAmount(orderAmount);
        diff.setFlowAmount(flowAmount);
        diff.setDetail(detail);
        diff.setStatus(AiReconDiff.STATUS_OPEN);
        Date now = DateUtils.getNowDate();
        diff.setCreateBy(operator);
        diff.setCreateTime(now);
        diff.setUpdateBy(operator);
        diff.setUpdateTime(now);
        return diff;
    }

    private boolean isPaidStatus(String payStatus) {
        return AiOrderStatus.PAY_PAID.equals(payStatus) || AiOrderStatus.PAY_REFUNDED.equals(payStatus);
    }

    private boolean sameAmount(BigDecimal left, BigDecimal right) {
        return nz(left).compareTo(nz(right)) == 0;
    }

    private BigDecimal rate(long numerator, long denominator) {
        if (denominator <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(numerator).divide(BigDecimal.valueOf(denominator), RATE_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private <T> List<T> safe(List<T> list) {
        return list == null ? List.of() : list;
    }

    private LocalDate[] normalizeRange(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.minusDays(DEFAULT_DAYS - 1L) : startDate;
        if (start.isAfter(end)) {
            LocalDate tmp = start;
            start = end;
            end = tmp;
        }
        if (ChronoUnit.DAYS.between(start, end) > MAX_DAYS) {
            start = end.minusDays(MAX_DAYS);
        }
        return new LocalDate[] {start, end};
    }

    private Date startOf(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private String diffTypeName(String type) {
        if (Objects.equals(type, AiReconDiff.TYPE_ORDER_NO_PAYMENT)) {
            return "订单无支付流水";
        }
        if (Objects.equals(type, AiReconDiff.TYPE_PAYMENT_NO_ORDER)) {
            return "支付流水无订单";
        }
        if (Objects.equals(type, AiReconDiff.TYPE_PAYMENT_AMOUNT_MISMATCH)) {
            return "支付金额不一致";
        }
        if (Objects.equals(type, AiReconDiff.TYPE_ORDER_NO_REFUND)) {
            return "订单无退款流水";
        }
        if (Objects.equals(type, AiReconDiff.TYPE_REFUND_NO_ORDER)) {
            return "退款流水无订单";
        }
        if (Objects.equals(type, AiReconDiff.TYPE_REFUND_AMOUNT_MISMATCH)) {
            return "退款金额不一致";
        }
        return type;
    }
}
