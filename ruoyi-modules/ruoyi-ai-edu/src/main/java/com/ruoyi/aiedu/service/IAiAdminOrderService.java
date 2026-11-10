package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiRefundRecord;

public interface IAiAdminOrderService {
    List<AiOrder> selectAllOrders(AiOrder order);

    AiOrder selectByOrderNo(String orderNo);

    List<AiPaymentRecord> selectPaymentsByOrderId(Long orderId);

    /**
     * 查询订单的退款流水。
     *
     * @param orderNo 订单号
     * @return 退款流水，无则为 null
     */
    AiRefundRecord selectRefundByOrderNo(String orderNo);

    /**
     * 后台退款：校验已支付 → 生成退款流水 → 调渠道退款 → 回收权益。
     *
     * @param orderNo  订单号
     * @param username 操作人
     * @return 退款流水
     */
    AiRefundRecord refundOrder(String orderNo, String username);
}
