package com.ruoyi.aiedu.domain;

/**
 * 订单与支付状态常量。
 *
 * <p>状态机（order_status / pay_status 同步推进）：</p>
 * <pre>
 *   CREATED / UNPAID ──支付成功──▶ PAID / PAID ──退款──▶ REFUNDED / REFUNDED
 *        │
 *        ├──用户取消──▶ CANCELLED / CLOSED
 *        └──超时关单──▶ CLOSED    / CLOSED
 * </pre>
 * <p>已关闭/已取消的订单仍可被支付回调改写为 PAID：钱已到账时以渠道为准，
 * 因此所有关闭动作都带 {@code pay_status = 'UNPAID'} 守卫。</p>
 *
 * @author ruoyi
 */
public final class AiOrderStatus {

    /** 订单已创建，等待支付 */
    public static final String ORDER_CREATED = "CREATED";
    /** 订单已支付 */
    public static final String ORDER_PAID = "PAID";
    /** 订单超时关闭 */
    public static final String ORDER_CLOSED = "CLOSED";
    /** 订单被用户取消 */
    public static final String ORDER_CANCELLED = "CANCELLED";
    /** 订单已退款 */
    public static final String ORDER_REFUNDED = "REFUNDED";

    /** 未支付 */
    public static final String PAY_UNPAID = "UNPAID";
    /** 已支付 */
    public static final String PAY_PAID = "PAID";
    /** 已关闭（用户取消或超时） */
    public static final String PAY_CLOSED = "CLOSED";
    /** 已退款 */
    public static final String PAY_REFUNDED = "REFUNDED";

    private AiOrderStatus() {
    }

    /**
     * 判断订单是否还处于可支付状态（已创建且未支付）。
     *
     * @param orderStatus 订单状态
     * @param payStatus   支付状态
     * @return true 为待支付
     */
    public static boolean isPayable(String orderStatus, String payStatus) {
        return ORDER_CREATED.equals(orderStatus) && PAY_UNPAID.equals(payStatus);
    }
}
