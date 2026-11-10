package com.ruoyi.aiedu.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderStatus;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.pay.AiPayChannelRegistry;
import com.ruoyi.aiedu.pay.IAiPayChannel;
import com.ruoyi.aiedu.pay.PayChannelOption;
import com.ruoyi.aiedu.service.IAiPayService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * 统一支付服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiPayServiceImpl implements IAiPayService {

    private static final Logger log = LoggerFactory.getLogger(AiPayServiceImpl.class);

    private final AiOrderMapper orderMapper;
    private final AiPayChannelRegistry channelRegistry;
    private final AiPayProperties payProperties;

    public AiPayServiceImpl(AiOrderMapper orderMapper, AiPayChannelRegistry channelRegistry,
                            AiPayProperties payProperties) {
        this.orderMapper = orderMapper;
        this.channelRegistry = channelRegistry;
        this.payProperties = payProperties;
    }

    @Override
    public AiPayOrderVO unifiedOrder(Long userId, String orderNo, String channelCode, String clientIp) {
        AiOrder order = orderMapper.selectByOrderNoAndUserId(orderNo, userId);
        if (order == null) {
            throw new ServiceException("订单不存在或无权限访问");
        }
        if (AiOrderStatus.PAY_PAID.equals(order.getPayStatus())) {
            throw new ServiceException("订单已支付，无需重复支付");
        }
        if (!AiOrderStatus.isPayable(order.getOrderStatus(), order.getPayStatus())) {
            throw new ServiceException("订单已关闭，请重新下单");
        }
        Date expireTime = resolveExpireTime(order);
        if (expireTime.getTime() <= System.currentTimeMillis()) {
            throw new ServiceException("订单已超时关闭，请重新下单");
        }

        String code = channelRegistry.resolveChannelCode(channelCode, order.getPayChannel());
        IAiPayChannel channel = channelRegistry.requireEnabled(code);

        // 记录用户选择的渠道，支付成功回调时会以渠道回传的渠道为准覆盖
        if (!code.equals(order.getPayChannel())) {
            orderMapper.updatePayChannel(order.getOrderId(), code, "system", DateUtils.getNowDate());
            order.setPayChannel(code);
        }

        AiPayOrderVO vo = channel.createOrder(order, clientIp, expireTime);
        log.info("统一下单 userId={} orderNo={} channel={} mode={}", userId, orderNo, code, vo.getPayMode());
        return vo;
    }

    @Override
    public List<PayChannelOption> listChannels() {
        List<PayChannelOption> options = new ArrayList<>();
        for (IAiPayChannel channel : channelRegistry.enabledChannels()) {
            options.add(new PayChannelOption(channel.getChannelCode(), channel.getChannelName(), channel.getPayMode()));
        }
        return options;
    }

    @Override
    public void closeChannelOrder(AiOrder order) {
        if (order == null || order.getPayChannel() == null) {
            return;
        }
        IAiPayChannel channel = channelRegistry.findEnabled(order.getPayChannel());
        if (channel == null) {
            return;
        }
        try {
            channel.closeOrder(order);
        } catch (Exception ex) {
            // 渠道关单失败不影响本地关单：未支付单会自行过期，且支付回调仍可把订单改为已支付
            log.warn("渠道关单失败 orderNo={} channel={} err={}",
                    order.getOrderNo(), order.getPayChannel(), ex.getMessage());
        }
    }

    /**
     * 订单过期时间 = 创建时间 + 配置的超时分钟数。
     */
    private Date resolveExpireTime(AiOrder order) {
        long minutes = payProperties.getOrderTimeoutMinutes() > 0 ? payProperties.getOrderTimeoutMinutes() : 30L;
        Date base = order.getCreateTime() == null ? DateUtils.getNowDate() : order.getCreateTime();
        return new Date(base.getTime() + minutes * 60_000L);
    }
}
