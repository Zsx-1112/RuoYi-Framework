package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.mapper.AiRefundRecordMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;

/**
 * 支付回调业务分支（回调验签之后的部分）。
 */
@ExtendWith(MockitoExtension.class)
class AiPayCallbackServiceImplTest {

    @Mock
    private AiOrderMapper orderMapper;
    @Mock
    private AiPaymentRecordMapper payRecordMapper;
    @Mock
    private IAiEntitlementService entitlementService;
    @Mock
    private AiPayProperties payProperties;
    @Mock
    private StringRedisTemplate redis;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private AiRefundRecordMapper refundRecordMapper;
    @Mock
    private IAiLessonPackageService lessonPackageService;

    private AiPayCallbackServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new AiPayCallbackServiceImpl();
        ReflectionTestUtils.setField(service, "orderMapper", orderMapper);
        ReflectionTestUtils.setField(service, "payRecordMapper", payRecordMapper);
        ReflectionTestUtils.setField(service, "entitlementService", entitlementService);
        ReflectionTestUtils.setField(service, "payProperties", payProperties);
        ReflectionTestUtils.setField(service, "redis", redis);
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        ReflectionTestUtils.setField(service, "refundRecordMapper", refundRecordMapper);
        ReflectionTestUtils.setField(service, "lessonPackageService", lessonPackageService);
    }

    @Test
    void refundFailedCallbackMarksRefundFailedAndKeepsOrderPaid() {
        stubPaidOrder();
        AiRefundRecord record = new AiRefundRecord();
        record.setRefundId(77L);
        record.setRefundNo("AIR1");
        record.setRefundStatus(AiRefundRecord.STATUS_PROCESSING);
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(record);

        boolean handled = service.handleVerified(callback("REFUND_FAILED", "5030009"));

        assertThat(handled).isTrue();
        verify(refundRecordMapper).updateRefundStatus(eq(77L), eq(AiRefundRecord.STATUS_FAILED),
                eq("5030009"), eq("system"), any(Date.class));
        verify(orderMapper, never()).updateOrderRefund(any(), any(), any());
        verify(entitlementService, never()).onOrderRefunded(any(), any());
    }

    @Test
    void refundFailedCallbackKeepsAlreadyRefundedOrderUntouched() {
        stubPaidOrder();
        AiRefundRecord record = new AiRefundRecord();
        record.setRefundId(77L);
        record.setRefundStatus(AiRefundRecord.STATUS_SUCCESS);
        when(refundRecordMapper.selectByOrderNo("AIE1")).thenReturn(record);

        service.handleVerified(callback("REFUND_FAILED", "5030009"));

        verify(refundRecordMapper, never()).updateRefundStatus(any(), any(), any(), any(), any());
    }

    private void stubPaidOrder() {
        AiOrder order = new AiOrder();
        order.setOrderId(9L);
        order.setOrderNo("AIE1");
        order.setUserId(1L);
        order.setAmount(new BigDecimal("30.00"));
        order.setOrderStatus("PAID");
        order.setPayStatus("PAID");
        when(orderMapper.selectByOrderNo("AIE1")).thenReturn(order);
        when(payProperties.getTimestampTolerance()).thenReturn(300L);
        when(redis.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
                .thenReturn(true);
    }

    private AiPayCallbackDTO callback(String payStatus, String tradeNo) {
        AiPayCallbackDTO dto = new AiPayCallbackDTO();
        dto.setOrderNo("AIE1");
        dto.setChannelCode("WECHAT");
        dto.setTradeNo(tradeNo);
        dto.setPayStatus(payStatus);
        dto.setPayAmount(new BigDecimal("30.00"));
        dto.setTimestamp(String.valueOf(Instant.now().getEpochSecond()));
        dto.setSign("WECHAT-VERIFIED");
        return dto;
    }
}
