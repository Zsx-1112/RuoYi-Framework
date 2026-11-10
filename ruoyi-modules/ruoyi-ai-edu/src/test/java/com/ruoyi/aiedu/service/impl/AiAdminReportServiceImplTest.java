package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiExportFile;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderStatus;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiReconDiff;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.domain.vo.AiChannelReportVO;
import com.ruoyi.aiedu.domain.vo.AiDailyReportVO;
import com.ruoyi.aiedu.domain.vo.AiReportSummaryVO;
import com.ruoyi.aiedu.mapper.AiReportMapper;

/**
 * 运营报表与订单对账口径。
 */
@ExtendWith(MockitoExtension.class)
class AiAdminReportServiceImplTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 1);

    @Mock
    private AiReportMapper reportMapper;

    @InjectMocks
    private AiAdminReportServiceImpl service;

    @Test
    void summaryFillsEveryDayAndComputesNetAmountAndRefundRate() {
        when(reportMapper.selectDailyCreated(any(), any())).thenReturn(List.of(daily(DAY, 5, 0, null, 0)));
        when(reportMapper.selectDailyPaid(any(), any())).thenReturn(List.of(daily(DAY, 0, 4, "400.00", 1)));
        when(reportMapper.selectDailyRefund(any(), any())).thenReturn(List.of(dailyRefund(DAY, 1, "100.00")));
        when(reportMapper.selectChannelPaid(any(), any())).thenReturn(List.of(channel("MOCK", 4, "400.00")));
        when(reportMapper.selectChannelRefund(any(), any())).thenReturn(List.of(channelRefund("MOCK", 1, "100.00")));

        AiReportSummaryVO summary = service.summary(DAY, DAY.plusDays(2));

        assertThat(summary.getDaily()).hasSize(3);
        assertThat(summary.getOrderCount()).isEqualTo(5);
        assertThat(summary.getPaidCount()).isEqualTo(4);
        assertThat(summary.getPaidAmount()).isEqualByComparingTo("400.00");
        assertThat(summary.getRefundCount()).isEqualTo(1);
        assertThat(summary.getRefundAmount()).isEqualByComparingTo("100.00");
        assertThat(summary.getNetAmount()).isEqualByComparingTo("300.00");
        assertThat(summary.getRefundRate()).isEqualByComparingTo("0.2500");
        assertThat(summary.getChannels()).hasSize(1);
        assertThat(summary.getChannels().get(0).getNetAmount()).isEqualByComparingTo("300.00");
    }

    @Test
    void reconcileFlagsPaidOrderWithoutPaymentFlow() {
        when(reportMapper.selectPaidOrders(any(), any())).thenReturn(List.of(order("O1", "100.00", AiOrderStatus.PAY_PAID)));

        int count = service.runReconcile(DAY, "tester");

        assertThat(count).isEqualTo(1);
        verify(reportMapper).deleteReconDiffByDate(DAY);
        ArgumentCaptor<AiReconDiff> captor = ArgumentCaptor.forClass(AiReconDiff.class);
        verify(reportMapper).insertReconDiff(captor.capture());
        assertThat(captor.getValue().getDiffType()).isEqualTo(AiReconDiff.TYPE_ORDER_NO_PAYMENT);
        assertThat(captor.getValue().getOrderNo()).isEqualTo("O1");
        assertThat(captor.getValue().getStatus()).isEqualTo(AiReconDiff.STATUS_OPEN);
    }

    @Test
    void reconcileFlagsPaymentAmountMismatch() {
        when(reportMapper.selectPaidOrders(any(), any())).thenReturn(List.of(order("O1", "100.00", AiOrderStatus.PAY_PAID)));
        when(reportMapper.selectSuccessPayments(any(), any())).thenReturn(List.of(payment("O1", "90.00")));

        int count = service.runReconcile(DAY, "tester");

        assertThat(count).isEqualTo(1);
        ArgumentCaptor<AiReconDiff> captor = ArgumentCaptor.forClass(AiReconDiff.class);
        verify(reportMapper).insertReconDiff(captor.capture());
        assertThat(captor.getValue().getDiffType()).isEqualTo(AiReconDiff.TYPE_PAYMENT_AMOUNT_MISMATCH);
        assertThat(captor.getValue().getFlowAmount()).isEqualByComparingTo("90.00");
    }

    @Test
    void reconcileAcceptsCrossDayRefundOfRefundedOrder() {
        when(reportMapper.selectPaidOrders(any(), any())).thenReturn(List.of());
        when(reportMapper.selectSuccessRefunds(any(), any())).thenReturn(List.of(refund("O2", "100.00")));
        when(reportMapper.selectOrdersByOrderNos(List.of("O2")))
                .thenReturn(List.of(order("O2", "100.00", AiOrderStatus.PAY_REFUNDED)));

        int count = service.runReconcile(DAY, "tester");

        assertThat(count).isZero();
        verify(reportMapper, never()).insertReconDiff(any());
    }

    @Test
    void reconcileFlagsCrossDayRefundAmountMismatch() {
        when(reportMapper.selectPaidOrders(any(), any())).thenReturn(List.of());
        when(reportMapper.selectSuccessRefunds(any(), any())).thenReturn(List.of(refund("O4", "80.00")));
        when(reportMapper.selectOrdersByOrderNos(List.of("O4")))
                .thenReturn(List.of(order("O4", "100.00", AiOrderStatus.PAY_REFUNDED)));

        int count = service.runReconcile(DAY, "tester");

        assertThat(count).isEqualTo(1);
        ArgumentCaptor<AiReconDiff> captor = ArgumentCaptor.forClass(AiReconDiff.class);
        verify(reportMapper).insertReconDiff(captor.capture());
        assertThat(captor.getValue().getDiffType()).isEqualTo(AiReconDiff.TYPE_REFUND_AMOUNT_MISMATCH);
        assertThat(captor.getValue().getFlowAmount()).isEqualByComparingTo("80.00");
    }

    @Test
    void reconcileFlagsRefundFlowForOrderStillPaid() {
        when(reportMapper.selectPaidOrders(any(), any())).thenReturn(List.of());
        when(reportMapper.selectSuccessRefunds(any(), any())).thenReturn(List.of(refund("O3", "100.00")));
        when(reportMapper.selectOrdersByOrderNos(List.of("O3")))
                .thenReturn(List.of(order("O3", "100.00", AiOrderStatus.PAY_PAID)));

        int count = service.runReconcile(DAY, "tester");

        assertThat(count).isEqualTo(1);
        ArgumentCaptor<AiReconDiff> captor = ArgumentCaptor.forClass(AiReconDiff.class);
        verify(reportMapper).insertReconDiff(captor.capture());
        assertThat(captor.getValue().getDiffType()).isEqualTo(AiReconDiff.TYPE_REFUND_NO_ORDER);
        assertThat(captor.getValue().getRefundNo()).isEqualTo("R-O3");
    }

    @Test
    void exportOrdersProducesReadableWorkbook() throws Exception {
        AiOrder paid = order("O1", "100.00", AiOrderStatus.PAY_REFUNDED);
        paid.setPayChannel("MOCK");
        when(reportMapper.selectPaidOrders(any(), any())).thenReturn(List.of(paid));
        when(reportMapper.selectRefundsByOrderNos(eq(List.of("O1")))).thenReturn(List.of(refund("O1", "100.00")));

        AiExportFile file = service.exportOrders(DAY, DAY, null);

        assertThat(file.getFileName()).endsWith(".xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook(new java.io.ByteArrayInputStream(file.getContent()))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("订单号");
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("O1");
            assertThat(sheet.getRow(1).getCell(4).getNumericCellValue()).isEqualTo(100.0);
        }
    }

    private AiDailyReportVO daily(LocalDate day, long orderCount, long paidCount, String paidAmount,
                                  long packageCount) {
        AiDailyReportVO row = new AiDailyReportVO();
        row.setBizDate(day);
        row.setOrderCount(orderCount);
        row.setPaidCount(paidCount);
        row.setPaidAmount(paidAmount == null ? BigDecimal.ZERO : new BigDecimal(paidAmount));
        row.setLessonPackageCount(packageCount);
        return row;
    }

    private AiDailyReportVO dailyRefund(LocalDate day, long refundCount, String refundAmount) {
        AiDailyReportVO row = new AiDailyReportVO();
        row.setBizDate(day);
        row.setRefundCount(refundCount);
        row.setRefundAmount(new BigDecimal(refundAmount));
        return row;
    }

    private AiChannelReportVO channel(String code, long paidCount, String amount) {
        AiChannelReportVO vo = new AiChannelReportVO();
        vo.setChannelCode(code);
        vo.setPaidCount(paidCount);
        vo.setPaidAmount(new BigDecimal(amount));
        return vo;
    }

    private AiChannelReportVO channelRefund(String code, long refundCount, String amount) {
        AiChannelReportVO vo = new AiChannelReportVO();
        vo.setChannelCode(code);
        vo.setRefundCount(refundCount);
        vo.setRefundAmount(new BigDecimal(amount));
        return vo;
    }

    private AiOrder order(String orderNo, String amount, String payStatus) {
        AiOrder order = new AiOrder();
        order.setOrderNo(orderNo);
        order.setAmount(new BigDecimal(amount));
        order.setPayStatus(payStatus);
        order.setOrderStatus(AiOrderStatus.ORDER_PAID);
        return order;
    }

    private AiPaymentRecord payment(String orderNo, String amount) {
        AiPaymentRecord payment = new AiPaymentRecord();
        payment.setOrderNo(orderNo);
        payment.setPayAmount(new BigDecimal(amount));
        return payment;
    }

    private AiRefundRecord refund(String orderNo, String amount) {
        AiRefundRecord refund = new AiRefundRecord();
        refund.setRefundNo("R-" + orderNo);
        refund.setOrderNo(orderNo);
        refund.setRefundAmount(new BigDecimal(amount));
        return refund;
    }
}
