package com.ruoyi.aiedu.service.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderStatus;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.pay.AiPayChannelRegistry;
import com.ruoyi.aiedu.pay.AiPayContext;
import com.ruoyi.aiedu.pay.AiPayQueryResult;
import com.ruoyi.aiedu.pay.IAiPayChannel;
import com.ruoyi.aiedu.pay.PayChannelOption;
import com.ruoyi.aiedu.pay.wechat.WechatOpenIdService;
import com.ruoyi.aiedu.pay.wechat.WechatPayChannel;
import com.ruoyi.aiedu.service.IAiPayCallbackService;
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
    private static final int SYNC_BATCH_SIZE = 50;
    private static final String SYSTEM_OPERATOR = "system";

    private final AiOrderMapper orderMapper;
    private final AiPayChannelRegistry channelRegistry;
    private final AiPayProperties payProperties;
    private final WechatOpenIdService wechatOpenIdService;
    private final IAiPayCallbackService payCallbackService;

    public AiPayServiceImpl(AiOrderMapper orderMapper, AiPayChannelRegistry channelRegistry,
                            AiPayProperties payProperties, WechatOpenIdService wechatOpenIdService,
                            IAiPayCallbackService payCallbackService) {
        this.orderMapper = orderMapper;
        this.channelRegistry = channelRegistry;
        this.payProperties = payProperties;
        this.wechatOpenIdService = wechatOpenIdService;
        this.payCallbackService = payCallbackService;
    }

    @Override
    public AiPayOrderVO unifiedOrder(Long userId, String orderNo, String channelCode, String clientIp) {
        return unifiedOrder(userId, orderNo, channelCode, clientIp, null, null);
    }

    @Override
    public AiPayOrderVO unifiedOrder(Long userId, String orderNo, String channelCode, String clientIp,
                                     String payMode, String wxCode) {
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
            orderMapper.updatePayChannel(order.getOrderId(), code, SYSTEM_OPERATOR, DateUtils.getNowDate());
            order.setPayChannel(code);
        }

        String mode = normalizeMode(payMode, wxCode);
        String openId = resolveOpenId(channel, userId, mode, wxCode);
        AiPayContext context = new AiPayContext(clientIp, mode, openId, expireTime);

        AiPayOrderVO vo = channel.createOrder(order, context);
        log.info("统一下单 userId={} orderNo={} channel={} mode={} payMode={}",
                userId, orderNo, code, mode, vo.getPayMode());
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

    @Override
    public int syncPendingPayments() {
        long minutes = payProperties.getOrderTimeoutMinutes() > 0
                ? payProperties.getOrderTimeoutMinutes() : 30L;
        Date now = new Date();
        // 覆盖「刚下单」到「已超时 10 分钟」的区间；更早的订单本地已关单，无需再补
        Date to = new Date(now.getTime() - 60_000L);
        Date from = new Date(now.getTime() - (minutes + 10) * 60_000L);
        List<AiOrder> orders = orderMapper.selectSyncableOrders(from, to, SYNC_BATCH_SIZE);
        int fixed = 0;
        for (AiOrder order : orders) {
            IAiPayChannel channel = channelRegistry.findEnabled(order.getPayChannel());
            if (channel == null) {
                continue;
            }
            try {
                AiPayQueryResult result = channel.query(order);
                if (result == null || !result.isPaid()) {
                    continue;
                }
                payCallbackService.handleVerified(buildSyncCallback(order, result));
                fixed++;
                log.warn("主动查单补单成功 orderNo={} channel={} tradeNo={}",
                        order.getOrderNo(), order.getPayChannel(), result.tradeNo());
            } catch (Exception ex) {
                log.warn("主动查单失败 orderNo={} err={}", order.getOrderNo(), ex.getMessage());
            }
        }
        return fixed;
    }

    private AiPayCallbackDTO buildSyncCallback(AiOrder order, AiPayQueryResult result) {
        AiPayCallbackDTO dto = new AiPayCallbackDTO();
        dto.setOrderNo(order.getOrderNo());
        dto.setChannelCode(order.getPayChannel());
        dto.setTradeNo(result.tradeNo());
        dto.setPayStatus("SUCCESS");
        dto.setPayAmount(result.paidAmount() != null ? result.paidAmount() : order.getAmount());
        dto.setTimestamp(String.valueOf(Instant.now().getEpochSecond()));
        dto.setSign("QUERY-SYNC");
        return dto;
    }

    /**
     * 归一化支付方式：显式传入优先；只传了 wx.login 的 code 视为小程序支付。
     */
    private String normalizeMode(String payMode, String wxCode) {
        if (StringUtils.hasText(payMode)) {
            return payMode.trim().toUpperCase(Locale.ROOT);
        }
        return StringUtils.hasText(wxCode) ? WechatPayChannel.MODE_JSAPI : null;
    }

    /**
     * 解析微信 JSAPI 支付所需的 openid（优先读缓存，其次用 code 换取）。
     */
    private String resolveOpenId(IAiPayChannel channel, Long userId, String mode, String wxCode) {
        if (!(channel instanceof WechatPayChannel)) {
            return null;
        }
        if (WechatPayChannel.MODE_NATIVE.equals(mode)) {
            return null;
        }
        String channelCode = channel.getChannelCode();
        String openId = wechatOpenIdService.cached(channelCode, userId);
        if (!StringUtils.hasText(openId) && StringUtils.hasText(wxCode)) {
            openId = wechatOpenIdService.exchange(channelCode, userId, wxCode);
        }
        if (!StringUtils.hasText(openId) && (mode == null || WechatPayChannel.MODE_JSAPI.equals(mode))) {
            throw new ServiceException("小程序支付需要微信登录凭证，请重新进入小程序后重试");
        }
        return openId;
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
