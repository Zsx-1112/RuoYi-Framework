package com.ruoyi.aiedu.pay;

import java.math.BigDecimal;
import java.util.Date;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.vo.AiPayOrderVO;

/**
 * 支付渠道适配器。
 *
 * <p>新增一个渠道只需实现本接口并配置 {@code aiedu.pay.channels.<code>}，
 * 上层订单服务不感知具体渠道协议。</p>
 *
 * @author ruoyi
 */
public interface IAiPayChannel {

    /**
     * 渠道编码（与 {@code aiedu.pay.channel-secret} 的 key 一致）。
     *
     * @return 渠道编码
     */
    String getChannelCode();

    /**
     * 渠道展示名称。
     *
     * @return 渠道名称
     */
    String getChannelName();

    /**
     * 渠道是否可用（已启用且必要参数齐全）。
     *
     * @return true 为可用
     */
    boolean isEnabled();

    /**
     * 渠道支付方式：MOCK / REDIRECT / QRCODE / PREPAY。
     *
     * @return 支付方式
     */
    String getPayMode();

    /**
     * 统一下单，返回前端唤起支付所需的参数。
     *
     * @param order      本地订单
     * @param clientIp   下单客户端 IP
     * @param expireTime 订单过期时间
     * @return 支付参数
     */
    AiPayOrderVO createOrder(AiOrder order, String clientIp, Date expireTime);

    /**
     * 渠道关单（关闭未支付的渠道单）。默认不处理，由实现类按渠道能力覆盖。
     *
     * @param order 本地订单
     */
    default void closeOrder(AiOrder order) {
        // 多数渠道的未支付单会自行过期，默认无需主动关单
    }

    /**
     * 渠道退款。
     *
     * @param order        本地订单
     * @param refundNo     本地退款单号
     * @param refundAmount 退款金额
     * @param reason       退款原因
     * @return 渠道退款单号
     */
    String refund(AiOrder order, String refundNo, BigDecimal refundAmount, String reason);
}
