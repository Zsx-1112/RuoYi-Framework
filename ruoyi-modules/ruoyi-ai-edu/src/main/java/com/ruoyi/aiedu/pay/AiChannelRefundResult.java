package com.ruoyi.aiedu.pay;

/**
 * 渠道退款结果。
 *
 * <p>{@code settled = false} 表示渠道只是「受理了退款」（微信返回 PROCESSING），
 * 资金尚未到账，本地订单必须保持已支付，等渠道退款回调再落最终状态。</p>
 *
 * @param channelRefundNo 渠道退款单号
 * @param settled         渠道是否已明确退款成功（同步确认）
 * @author ruoyi
 */
public record AiChannelRefundResult(String channelRefundNo, boolean settled) {

    /**
     * 渠道同步确认退款成功。
     *
     * @param channelRefundNo 渠道退款单号
     * @return 结果
     */
    public static AiChannelRefundResult settled(String channelRefundNo) {
        return new AiChannelRefundResult(channelRefundNo, true);
    }

    /**
     * 渠道已受理、等待异步回调。
     *
     * @param channelRefundNo 渠道退款单号
     * @return 结果
     */
    public static AiChannelRefundResult processing(String channelRefundNo) {
        return new AiChannelRefundResult(channelRefundNo, false);
    }
}
