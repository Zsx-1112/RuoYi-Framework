package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.service.IAiAdminOrderService;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

@Service
public class AiAdminOrderServiceImpl implements IAiAdminOrderService {

    private final AiOrderMapper aiOrderMapper;
    private final AiPaymentRecordMapper aiPaymentRecordMapper;
    private final IAiEntitlementService entitlementService;

    public AiAdminOrderServiceImpl(AiOrderMapper aiOrderMapper,
                                   AiPaymentRecordMapper aiPaymentRecordMapper,
                                   IAiEntitlementService entitlementService) {
        this.aiOrderMapper = aiOrderMapper;
        this.aiPaymentRecordMapper = aiPaymentRecordMapper;
        this.entitlementService = entitlementService;
    }

    @Override
    public List<AiOrder> selectAllOrders(AiOrder order) {
        return aiOrderMapper.selectAllOrders(order);
    }

    @Override
    public AiOrder selectByOrderNo(String orderNo) {
        return aiOrderMapper.selectByOrderNo(orderNo);
    }

    @Override
    public List<AiPaymentRecord> selectPaymentsByOrderId(Long orderId) {
        return aiPaymentRecordMapper.selectByOrderId(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundOrder(String orderNo, String username) {
        AiOrder order = aiOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        if ("REFUNDED".equals(order.getOrderStatus())) {
            throw new ServiceException("订单已退款");
        }
        Date now = DateUtils.getNowDate();
        // UPDATE 带 order_status != 'REFUNDED' 守卫，0 行说明并发下已被退款
        if (aiOrderMapper.updateOrderRefund(order.getOrderId(), username, now) == 0) {
            throw new ServiceException("订单已退款");
        }
        entitlementService.onOrderRefunded(order.getUserId(), username);
    }
}
