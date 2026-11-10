package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.pay.AiPayChannelRegistry;
import com.ruoyi.aiedu.pay.AiPayContext;
import com.ruoyi.aiedu.pay.AiPayQueryResult;
import com.ruoyi.aiedu.pay.IAiPayChannel;
import com.ruoyi.aiedu.pay.PayChannelOption;
import com.ruoyi.aiedu.pay.wechat.WechatOpenIdService;
import com.ruoyi.aiedu.service.IAiPayCallbackService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * 统一下单（渠道适配层）测试。
 */
@ExtendWith(MockitoExtension.class)
class AiPayServiceImplTest {

    @Mock
    private AiOrderMapper orderMapper;

    @Mock
    private AiPayChannelRegistry channelRegistry;

    @Mock
    private AiPayProperties payProperties;

    @Mock
    private IAiPayChannel channel;

    @Mock
    private WechatOpenIdService wechatOpenIdService;

    @Mock
    private IAiPayCallbackService payCallbackService;

    @InjectMocks
    private AiPayServiceImpl service;

    @Test
    void unifiedOrderRejectsPaidOrder() {
        when(orderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(buildOrder("PAID", "PAID"));

        assertThatThrownBy(() -> service.unifiedOrder(1L, "AIE1", null, "127.0.0.1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已支付");
    }

    @Test
    void unifiedOrderRejectsClosedOrder() {
        when(orderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(buildOrder("CLOSED", "CLOSED"));

        assertThatThrownBy(() -> service.unifiedOrder(1L, "AIE1", null, "127.0.0.1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已关闭");
    }

    @Test
    void unifiedOrderRejectsExpiredOrder() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setCreateTime(new Date(System.currentTimeMillis() - 2 * 60 * 60 * 1000L));
        when(orderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(order);
        when(payProperties.getOrderTimeoutMinutes()).thenReturn(30L);

        assertThatThrownBy(() -> service.unifiedOrder(1L, "AIE1", null, "127.0.0.1"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("已超时");
    }

    @Test
    void unifiedOrderRoutesToSelectedChannelAndPersistsChoice() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        when(orderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(order);
        when(payProperties.getOrderTimeoutMinutes()).thenReturn(30L);
        when(channelRegistry.resolveChannelCode("wx", "MOCK")).thenReturn("wx");
        when(channelRegistry.requireEnabled("wx")).thenReturn(channel);
        when(channel.createOrder(eq(order), any(AiPayContext.class))).thenReturn(buildPayVo("wx"));

        AiPayOrderVO vo = service.unifiedOrder(1L, "AIE1", "wx", "127.0.0.1");

        assertThat(vo.getChannelCode()).isEqualTo("wx");
        verify(orderMapper).updatePayChannel(eq(9L), eq("wx"), eq("system"), any(Date.class));
        assertThat(order.getPayChannel()).isEqualTo("wx");
    }

    @Test
    void unifiedOrderSkipsChannelUpdateWhenChannelUnchanged() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setPayChannel("wx");
        when(orderMapper.selectByOrderNoAndUserId("AIE1", 1L)).thenReturn(order);
        when(payProperties.getOrderTimeoutMinutes()).thenReturn(30L);
        when(channelRegistry.resolveChannelCode(null, "wx")).thenReturn("wx");
        when(channelRegistry.requireEnabled("wx")).thenReturn(channel);
        when(channel.createOrder(eq(order), any(AiPayContext.class))).thenReturn(buildPayVo("wx"));

        service.unifiedOrder(1L, "AIE1", null, null);

        verify(orderMapper, never()).updatePayChannel(any(), any(), any(), any());
    }

    @Test
    void listChannelsOnlyReturnsEnabledOnes() {
        when(channelRegistry.enabledChannels()).thenReturn(List.of(channel));
        when(channel.getChannelCode()).thenReturn("wx");
        when(channel.getChannelName()).thenReturn("微信支付");
        when(channel.getPayMode()).thenReturn("PREPAY");

        List<PayChannelOption> options = service.listChannels();

        assertThat(options).containsExactly(new PayChannelOption("wx", "微信支付", "PREPAY"));
    }

    @Test
    void closeChannelOrderSwallowsChannelErrors() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        when(channelRegistry.findEnabled("MOCK")).thenReturn(channel);
        org.mockito.Mockito.doThrow(new ServiceException("渠道不可达")).when(channel).closeOrder(order);

        // 渠道关单失败只记日志，不能影响本地关单
        service.closeChannelOrder(order);

        verify(channel).closeOrder(order);
    }

    @Test
    void closeChannelOrderIgnoresUnknownChannel() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setPayChannel("legacy");
        when(channelRegistry.findEnabled("legacy")).thenReturn(null);

        service.closeChannelOrder(order);

        verify(channel, never()).closeOrder(any());
    }

    @Test
    void syncPendingPaymentsFeedsPaidChannelOrderThroughVerifiedCallback() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setPayChannel("WECHAT");
        when(payProperties.getOrderTimeoutMinutes()).thenReturn(30L);
        when(orderMapper.selectSyncableOrders(any(), any(), anyInt())).thenReturn(List.of(order));
        when(channelRegistry.findEnabled("WECHAT")).thenReturn(channel);
        when(channel.query(order)).thenReturn(
                new AiPayQueryResult(AiPayQueryResult.STATE_SUCCESS, "4200001", new BigDecimal("30.00")));

        int fixed = service.syncPendingPayments();

        assertThat(fixed).isEqualTo(1);
        ArgumentCaptor<AiPayCallbackDTO> captor = ArgumentCaptor.forClass(AiPayCallbackDTO.class);
        verify(payCallbackService).handleVerified(captor.capture());
        assertThat(captor.getValue().getOrderNo()).isEqualTo("AIE1");
        assertThat(captor.getValue().getPayStatus()).isEqualTo("SUCCESS");
        assertThat(captor.getValue().getTradeNo()).isEqualTo("4200001");
        assertThat(captor.getValue().getPayAmount()).isEqualByComparingTo("30.00");
    }

    @Test
    void syncPendingPaymentsSkipsOrderStillUnpaidAtChannel() {
        AiOrder order = buildOrder("CREATED", "UNPAID");
        order.setPayChannel("WECHAT");
        when(payProperties.getOrderTimeoutMinutes()).thenReturn(30L);
        when(orderMapper.selectSyncableOrders(any(), any(), anyInt())).thenReturn(List.of(order));
        when(channelRegistry.findEnabled("WECHAT")).thenReturn(channel);
        when(channel.query(order)).thenReturn(new AiPayQueryResult("NOTPAY", null, null));

        assertThat(service.syncPendingPayments()).isZero();
        verify(payCallbackService, never()).handleVerified(any());
    }

    private AiPayOrderVO buildPayVo(String channelCode) {
        AiPayOrderVO vo = new AiPayOrderVO();
        vo.setOrderNo("AIE1");
        vo.setChannelCode(channelCode);
        vo.setPayMode("PREPAY");
        return vo;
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
