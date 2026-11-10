package com.ruoyi.aiedu.domain;

/**
 * 订单商品类型。
 *
 * <p>同一个订单表承载两类商品，支付成功后的处理完全不同：
 * 会员订单发放套餐额度并按到期时间生效；课时包订单把课时充入班级课时账户，
 * 不参与会员套餐与额度解析。因此所有「按订单解析会员权益」的查询都必须过滤
 * {@link #MEMBERSHIP}。</p>
 *
 * @author ruoyi
 */
public final class AiOrderItemType {
    /** 会员套餐 */
    public static final String MEMBERSHIP = "MEMBERSHIP";
    /** 课时包 */
    public static final String LESSON_PACKAGE = "LESSON_PACKAGE";

    private AiOrderItemType() {
    }

    /**
     * 是否为课时包订单。
     *
     * @param itemType 商品类型（历史数据为空时按会员订单处理）
     * @return true 为课时包订单
     */
    public static boolean isLessonPackage(String itemType) {
        return LESSON_PACKAGE.equalsIgnoreCase(itemType);
    }
}
