package com.ruoyi.aiedu.pay;

import java.math.BigDecimal;
import java.util.Date;

import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;

/**
 * 模拟支付渠道：仅用于开发/测试环境。
 *
 * <p>是否可用完全由 {@code aiedu.pay.mock-enabled} 决定，
 * 生产环境必须关闭（控制器另有 profile 兜底拦截）。</p>
 *
 * @author ruoyi
 */
public class MockPayChannel implements IAiPayChannel {

    public static final String CHANNEL_CODE = "MOCK";

    private final AiPayProperties payProperties;

    public MockPayChannel(AiPayProperties payProperties) {
        this.payProperties = payProperties;
    }

    @Override
    public String getChannelCode() {
        return CHANNEL_CODE;
    }

    @Override
    public String getChannelName() {
        return "模拟支付";
    }

    @Override
    public boolean isEnabled() {
        return payProperties.isMockEnabled();
    }

    @Override
    public String getPayMode() {
        return "MOCK";
    }

    @Override
    public AiPayOrderVO createOrder(AiOrder order, String clientIp, Date expireTime) {
        AiPayOrderVO vo = new AiPayOrderVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setPlanName(order.getPlanName());
        vo.setAmount(order.getAmount());
        vo.setChannelCode(CHANNEL_CODE);
        vo.setChannelName(getChannelName());
        vo.setPayMode(getPayMode());
        vo.setExpireTime(expireTime);
        return vo;
    }

    @Override
    public String refund(AiOrder order, String refundNo, BigDecimal refundAmount, String reason) {
        // 模拟渠道无真实资金流，直接把本地退款单号当作渠道退款单号
        return refundNo;
    }
}
