package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.vo.AiOrderVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.aiedu.service.IAiPayService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * AiOrderServiceImpl 订单状态机测试。
 */
@ExtendWith(MockitoExtension.class)
class AiOrderServiceImplTest {

    @Mock
    private AiOrderMapper aiOrderMapper;

    @Mock
    private AiPaymentRecordMapper aiPaymentRecordMapper;

    @Mock
    private IAiEntitlementService aiEntitlementService;

    @Mock
    private IAiPayService aiPayService;

    @Mock
    private IAiLessonPackageService lessonPackageService;

    @Mock
    private AiClassMapper aiClassMapper;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AiOrderServiceImpl service;

    @Test
    void cancelRejectsPaidOrder() {
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(buildOrder("CREATED", "PAID"));

        assertThatThrownBy(() -> service.cancel(1L, "u", "AIE1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已支付");

        verify(aiOrderMapper, never()).closeUnpaidOrder(any(), any(), any(), any());
    }

    @Test
    void cancelRejectsAlreadyClosedOrder() {
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(buildOrder("CLOSED", "CLOSED"));

        assertThatThrownBy(() -> service.cancel(1L, "u", "AIE1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已关闭");
    }

    @Test
    void cancelClosesChannelAndMarksOrderCancelled() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(order);
        when(aiOrderMapper.closeUnpaidOrder(eq(9L), eq("CANCELLED"), eq("u"), any(Date.class))).thenReturn(1);

        AiOrderVO vo = service.cancel(1L, "u", "AIE1");

        assertThat(vo.getOrderStatus()).isEqualTo("CANCELLED");
        assertThat(vo.getPayStatus()).isEqualTo("CLOSED");
        verify(aiPayService).closeChannelOrder(order);
    }

    @Test
    void cancelFailsWhenStatusChangedConcurrently() {
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(buildOrder("CREATED", "UNPAID"));
        when(aiOrderMapper.closeUnpaidOrder(eq(9L), eq("CANCELLED"), eq("u"), any(Date.class))).thenReturn(0);

        assertThatThrownBy(() -> service.cancel(1L, "u", "AIE1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("状态已变更");
    }

    @Test
    void closeExpiredOrdersClosesUnpaidOnesAndSkipsFailedRows() {
        AiOrder first = buildOrder("CREATED", "UNPAID");
        first.setOrderId(1L);
        AiOrder second = buildOrder("CREATED", "UNPAID");
        second.setOrderId(2L);
        when(aiOrderMapper.selectExpiredUnpaidOrders(any(Date.class), eq(200)))
                .thenReturn(List.of(first, second));
        when(aiOrderMapper.closeUnpaidOrder(eq(1L), eq("CLOSED"), eq("system"), any(Date.class))).thenReturn(1);
        when(aiOrderMapper.closeUnpaidOrder(eq(2L), eq("CLOSED"), eq("system"), any(Date.class))).thenReturn(0);

        int closed = service.closeExpiredOrders(30);

        assertThat(closed).isEqualTo(1);
        verify(aiPayService).closeChannelOrder(first);
        verify(aiPayService).closeChannelOrder(second);
    }

    @Test
    void closeExpiredOrdersReturnsZeroWhenNothingExpired() {
        when(aiOrderMapper.selectExpiredUnpaidOrders(any(Date.class), eq(200))).thenReturn(List.of());

        assertThat(service.closeExpiredOrders(30)).isZero();
        verify(aiOrderMapper, never()).closeUnpaidOrder(any(), any(), any(), any());
    }

    @Test
    void mockPayStacksRenewalFromCurrentExpiry() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setUserId(1L);
        order.setPlanCode("PRO");
        Date currentExpiry = DateUtils.addMonths(DateUtils.getNowDate(), 5);
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(order);
        when(aiEntitlementService.resolvePlanDurationMonths("PRO")).thenReturn(1);
        when(aiEntitlementService.resolveEffectiveStartTime(1L, "PRO")).thenReturn(currentExpiry);
        when(aiOrderMapper.updatePaySuccessWithChannel(eq(9L), eq("MOCK"), eq("AIE1-PAY"), any(Date.class),
                eq(currentExpiry), eq(DateUtils.addMonths(currentExpiry, 1)), eq("u"), any(Date.class)))
                .thenReturn(1);

        AiOrderVO vo = service.mockPay(1L, "u", "AIE1");

        assertThat(vo.getOrderStatus()).isEqualTo("PAID");
        assertThat(vo.getEffectiveStartTime()).isEqualTo(currentExpiry);
        verify(aiPaymentRecordMapper).insertAiPaymentRecord(any(AiPaymentRecord.class));
        verify(aiEntitlementService).onOrderPaid(1L, "u");
    }

    @Test
    void mockPayRejectsClosedOrder() {
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(buildOrder("CLOSED", "CLOSED"));

        assertThatThrownBy(() -> service.mockPay(1L, "u", "AIE1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已关闭");

        verify(aiOrderMapper, never()).updatePaySuccessWithChannel(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void createLessonPackageOrderBindsClassAndStudent() throws Exception {
        com.ruoyi.aiedu.domain.dto.AiOrderCreateDTO dto = new com.ruoyi.aiedu.domain.dto.AiOrderCreateDTO();
        dto.setItemType("LESSON_PACKAGE");
        dto.setPackageId(3L);
        dto.setClassId(5L);

        com.ruoyi.aiedu.domain.AiLessonPackage pkg = new com.ruoyi.aiedu.domain.AiLessonPackage();
        pkg.setPackageId(3L);
        pkg.setPackageName("标准课时包");
        pkg.setLessonCount(30);
        pkg.setPriceAmount(new BigDecimal("999.00"));
        when(lessonPackageService.resolvePurchasable(3L, 5L, 1L, 1L)).thenReturn(pkg);
        when(objectMapper.writeValueAsString(pkg)).thenReturn("{}");

        AiOrderVO vo = service.create(1L, "u", dto);

        assertThat(vo.getItemType()).isEqualTo("LESSON_PACKAGE");
        assertThat(vo.getLessonCount()).isEqualTo(30);
        assertThat(vo.getStudentUserId()).isEqualTo(1L);
        assertThat(vo.getClassId()).isEqualTo(5L);
        assertThat(vo.getAmount()).isEqualByComparingTo("999.00");
        verify(aiOrderMapper).insertAiOrder(any(AiOrder.class));
        verify(aiEntitlementService, never()).listAvailablePlans(any());
    }

    @Test
    void mockPayLessonPackageGrantsLessonsInsteadOfEntitlement() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setItemType("LESSON_PACKAGE");
        order.setClassId(5L);
        order.setStudentUserId(1L);
        order.setLessonCount(30);
        when(aiOrderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(order);
        when(aiOrderMapper.updatePaySuccessWithChannel(eq(9L), eq("MOCK"), eq("AIE1-PAY"), any(Date.class),
                isNull(), isNull(), eq("u"), any(Date.class))).thenReturn(1);

        AiOrderVO vo = service.mockPay(1L, "u", "AIE1");

        assertThat(vo.getPayStatus()).isEqualTo("PAID");
        assertThat(vo.getEffectiveEndTime()).isNull();
        verify(lessonPackageService).grantForPaidOrder(order);
        verify(aiEntitlementService, never()).onOrderPaid(any(), any());
        verify(aiEntitlementService, never()).resolvePlanDurationMonths(any());
    }

    private AiOrder buildOrder(String orderStatus, String payStatus) {
        AiOrder order = new AiOrder();
        order.setOrderId(9L);
        order.setOrderNo("AIE1");
        order.setUserId(1L);
        order.setPlanCode("PRO");
        order.setPlanName("专业会员");
        order.setAmount(new BigDecimal("30.00"));
        order.setOrderStatus(orderStatus);
        order.setPayStatus(payStatus);
        order.setPayChannel("MOCK");
        order.setCreateTime(DateUtils.getNowDate());
        return order;
    }
}
