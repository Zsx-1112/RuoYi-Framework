package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;

public interface IAiAdminOrderService {
    List<AiOrder> selectAllOrders(AiOrder order);

    AiOrder selectByOrderNo(String orderNo);

    List<AiPaymentRecord> selectPaymentsByOrderId(Long orderId);

    void refundOrder(String orderNo, String username);
}
