package com.ruoyi.aiedu.pay;

import java.math.BigDecimal;

/**
 * 渠道订单查询结果（主动查单兜底用）。
 *
 * @param tradeState 渠道交易状态：SUCCESS / REFUND / NOTPAY / CLOSED / REVOKED / USERPAYING / PAYERROR
 * @param tradeNo    渠道交易号
 * @param paidAmount 渠道实付金额（分转元后）
 * @author ruoyi
 */
public record AiPayQueryResult(String tradeState, String tradeNo, BigDecimal paidAmount) {

    /** 渠道确认已支付 */
    public static final String STATE_SUCCESS = "SUCCESS";
    /** 渠道订单已关闭 */
    public static final String STATE_CLOSED = "CLOSED";
    /** 用户支付中 */
    public static final String STATE_USERPAYING = "USERPAYING";

    /**
     * 是否已支付成功。
     *
     * @return true 为已支付
     */
    public boolean isPaid() {
        return STATE_SUCCESS.equals(tradeState);
    }

    /**
     * 是否已关闭/撤销，可以同步关闭本地订单。
     *
     * @return true 为已关闭
     */
    public boolean isClosed() {
        return STATE_CLOSED.equals(tradeState) || "REVOKED".equals(tradeState);
    }
}
