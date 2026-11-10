package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.mapper.AiRefundRecordMapper;
import com.ruoyi.aiedu.pay.AiChannelRefundResult;
import com.ruoyi.aiedu.pay.AiPayChannelRegistry;
import com.ruoyi.aiedu.pay.IAiPayChannel;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * 后台退款流程测试。
 *
 * <p>核心约束：只有已支付订单能退款；渠道失败时订单保持已支付、流水置 FAILED；
 * 渠道成功后才回收权益，且退款必须有独立流水。</p>
 */
@ExtendWith(MockitoExtension.class)
class AiAdminOrderServiceImplTest {

    @Mock
    private AiOrderMapper orderMapper;

    @Mock
    private AiPaymentRecordMapper paymentRecordMapper;

    @Mock
    private AiRefundRecordMapper refundRecordMapper;

    @Mock
    private AiPayChannelRegistry channelRegistry;

    @Mock
    private IAiEntitlementService entitlementService;

    @Mock
    private IAiLessonPackageService lessonPackageService;

    @Mock
    private IAiPayChannel channel;

    @Mock
    private PlatformTransactionManager transactionManager;

    private AiAdminOrderServiceImpl service;

    @BeforeEach
    void setUp() {
        // 只有走到「渠道退款成功」的用例才会真正开启事务，其余用例不应因未使用而失败
        lenient().when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        service = new AiAdminOrderServiceImpl(orderMapper, paymentRecordMapper, refundRecordMapper,
                channelRegistry, entitlementService, lessonPackageService,
                new TransactionTemplate(transactionManager));
    }

    @Test
    void refundRejectsUnpaidOrder() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("CREATED", "UNPAID"));

        assertThatThrownBy(() -> service.refundOrder("AIE1", "admin"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("仅已支付订单可退款");

        verify(refundRecordMapper, never()).insertRefundRecord(any());
    }

    @Test
    void refundRejectsAlreadyRefundedOrder() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("REFUNDED", "REFUNDED"));

        assertThatThrownBy(() -> service.refundOrder("AIE1", "admin"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已退款");
    }

    @Test
    void refundRejectsWhenRefundRecordInProgress() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("PAID", "PAID"));
        AiRefundRecord existing = new AiRefundRecord();
        existing.setRefundStatus(AiRefundRecord.STATUS_PROCESSING);
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(existing);

        assertThatThrownBy(() -> service.refundOrder("AIE1", "admin"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("请勿重复退款");
    }

    @Test
    void refundCallsChannelThenMarksOrderRefundedAndRecomputesEntitlements() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("PAID", "PAID"));
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(null);
        when(channelRegistry.findEnabled("MOCK")).thenReturn(channel);
        when(channel.refundOrder(any(AiOrder.class), any(String.class), eq(new BigDecimal("30.00")),
                any(String.class))).thenReturn(AiChannelRefundResult.settled("WX-REFUND-1"));
        when(orderMapper.updateOrderRefund(eq(9L), eq("admin"), any(Date.class))).thenReturn(1);

        AiRefundRecord record = service.refundOrder("AIE1", "admin");

        assertThat(record.getRefundStatus()).isEqualTo(AiRefundRecord.STATUS_SUCCESS);
        assertThat(record.getChannelRefundNo()).isEqualTo("WX-REFUND-1");
        verify(refundRecordMapper).insertRefundRecord(any(AiRefundRecord.class));
        verify(refundRecordMapper).updateRefundStatus(any(), eq(AiRefundRecord.STATUS_SUCCESS),
                eq("WX-REFUND-1"), eq("admin"), any(Date.class));
        verify(entitlementService).onOrderRefunded(1L, "admin");
    }

    @Test
    void refundMarksRecordFailedAndKeepsOrderPaidWhenChannelFails() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("PAID", "PAID"));
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(null);
        when(channelRegistry.findEnabled("MOCK")).thenReturn(channel);
        when(channel.refundOrder(any(AiOrder.class), any(String.class), any(BigDecimal.class), any(String.class)))
                .thenThrow(new ServiceException("渠道超时"));

        assertThatThrownBy(() -> service.refundOrder("AIE1", "admin"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("渠道退款失败");

        verify(refundRecordMapper).updateRefundStatus(any(), eq(AiRefundRecord.STATUS_FAILED),
                isNull(), eq("admin"), any(Date.class));
        verify(orderMapper, never()).updateOrderRefund(any(), any(), any());
        verify(entitlementService, never()).onOrderRefunded(any(), any());
    }

    @Test
    void refundKeepsOrderPaidWhenChannelAcceptsAsynchronously() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("PAID", "PAID"));
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(null);
        when(channelRegistry.findEnabled("MOCK")).thenReturn(channel);
        when(channel.refundOrder(any(AiOrder.class), any(String.class), any(BigDecimal.class), any(String.class)))
                .thenReturn(AiChannelRefundResult.processing("5030001"));

        AiRefundRecord record = service.refundOrder("AIE1", "admin");

        assertThat(record.getRefundStatus()).isEqualTo(AiRefundRecord.STATUS_PROCESSING);
        assertThat(record.getChannelRefundNo()).isEqualTo("5030001");
        verify(refundRecordMapper).updateRefundStatus(any(), eq(AiRefundRecord.STATUS_PROCESSING),
                eq("5030001"), eq("admin"), any(Date.class));
        verify(orderMapper, never()).updateOrderRefund(any(), any(), any());
        verify(entitlementService, never()).onOrderRefunded(any(), any());
    }

    @Test
    void refundRejectsWhenChannelUnavailableForRealChannel() {
        AiOrder order = buildOrder("PAID", "PAID");
        order.setPayChannel("wx");
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(order);
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(null);
        when(channelRegistry.findEnabled("wx")).thenReturn(null);

        assertThatThrownBy(() -> service.refundOrder("AIE1", "admin"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("无法自动退款");

        verify(orderMapper, never()).updateOrderRefund(any(), any(), any());
    }

    @Test
    void refundReusesFailedRecordInsteadOfInsertingDuplicate() {
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(buildOrder("PAID", "PAID"));
        AiRefundRecord failed = new AiRefundRecord();
        failed.setRefundId(77L);
        failed.setRefundNo("AIR-OLD");
        failed.setRefundStatus(AiRefundRecord.STATUS_FAILED);
        failed.setCreateBy("admin");
        failed.setCreateTime(new Date());
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(failed);
        when(channelRegistry.findEnabled("MOCK")).thenReturn(channel);
        when(channel.refundOrder(any(AiOrder.class), eq("AIR-OLD"), any(BigDecimal.class), any(String.class)))
                .thenReturn(AiChannelRefundResult.settled("WX-REFUND-2"));
        when(orderMapper.updateOrderRefund(eq(9L), eq("admin"), any(Date.class))).thenReturn(1);

        AiRefundRecord record = service.refundOrder("AIE1", "admin");

        assertThat(record.getRefundId()).isEqualTo(77L);
        assertThat(record.getRefundNo()).isEqualTo("AIR-OLD");
        verify(refundRecordMapper, never()).insertRefundRecord(any());
        verify(refundRecordMapper).updateRefundStatus(eq(77L), eq(AiRefundRecord.STATUS_PROCESSING),
                isNull(), eq("admin"), any(Date.class));
    }

    @Test
    void refundLessonOrderRevokesLessonsInsteadOfEntitlements() {
        AiOrder order = buildOrder("PAID", "PAID");
        order.setItemType("LESSON_PACKAGE");
        order.setClassId(5L);
        order.setStudentUserId(1L);
        order.setLessonCount(30);
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(order);
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(null);
        when(channelRegistry.findEnabled("MOCK")).thenReturn(channel);
        when(channel.refundOrder(any(AiOrder.class), any(String.class), any(BigDecimal.class), any(String.class)))
                .thenReturn(AiChannelRefundResult.settled("WX-REFUND-3"));
        when(orderMapper.updateOrderRefund(eq(9L), eq("admin"), any(Date.class))).thenReturn(1);

        service.refundOrder("AIE1", "admin");

        verify(lessonPackageService).assertRefundable(order);
        verify(lessonPackageService).revokeForRefundedOrder(order, "admin");
        verify(entitlementService, never()).onOrderRefunded(any(), any());
    }

    @Test
    void refundLessonOrderStopsBeforeChannelWhenLessonsConsumed() {
        AiOrder order = buildOrder("PAID", "PAID");
        order.setItemType("LESSON_PACKAGE");
        order.setClassId(5L);
        order.setStudentUserId(1L);
        order.setLessonCount(30);
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(order);
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(null);
        org.mockito.Mockito.doThrow(new ServiceException("课时已消耗"))
                .when(lessonPackageService).assertRefundable(order);

        assertThatThrownBy(() -> service.refundOrder("AIE1", "admin"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("课时已消耗");

        verify(channelRegistry, never()).findEnabled(any());
        verify(refundRecordMapper, never()).insertRefundRecord(any());
        verify(orderMapper, never()).updateOrderRefund(any(), any(), any());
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
        return order;
    }
}
