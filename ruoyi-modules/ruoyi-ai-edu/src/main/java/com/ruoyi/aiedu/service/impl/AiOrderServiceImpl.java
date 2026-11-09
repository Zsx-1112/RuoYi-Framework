package com.ruoyi.aiedu.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.dto.AiOrderCreateDTO;
import com.ruoyi.aiedu.domain.vo.AiOrderVO;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.mapper.AiPlanMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiOrderService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

@Service
public class AiOrderServiceImpl implements IAiOrderService {
    private static final Logger log = LoggerFactory.getLogger(AiOrderServiceImpl.class);
    private static final String ORDER_STATUS_CREATED = "CREATED";
    private static final String ORDER_STATUS_PAID = "PAID";
    private static final String PAY_STATUS_UNPAID = "UNPAID";
    private static final String PAY_STATUS_PAID = "PAID";
    private static final int MAX_ORDER_NO_RETRY = 3;

    @Autowired
    private AiOrderMapper aiOrderMapper;

    @Autowired
    private AiPaymentRecordMapper aiPaymentRecordMapper;

    @Autowired
    private IAiEntitlementService aiEntitlementService;

    @Autowired
    private AiPlanMapper aiPlanMapper;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 创建订单。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param dto      订单创建参数
     * @return 订单视图对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiOrderVO create(Long userId, String username, AiOrderCreateDTO dto) {
        AiPlanVO selectedPlan = resolvePlan(dto.getPlanCode(), userId);
        Date now = DateUtils.getNowDate();
        AiOrder order = new AiOrder();
        order.setOrderNo(generateOrderNo(userId, now));
        order.setUserId(userId);
        order.setPlanId(selectedPlan.getPlanId());
        order.setPlanCode(selectedPlan.getPlanCode());
        order.setPlanName(selectedPlan.getName());
        order.setAmount(selectedPlan.getPriceAmount());
        order.setOrderStatus(ORDER_STATUS_CREATED);
        order.setPayStatus(PAY_STATUS_UNPAID);
        order.setPayChannel(dto.getPayChannel() != null ? dto.getPayChannel() : "MOCK");
        order.setSourceScene(dto.getSourceScene());
        order.setReturnPath(dto.getReturnPath());
        order.setSnapshotJson(writeSnapshot(selectedPlan));
        order.setCreateBy(username);
        order.setCreateTime(now);
        order.setUpdateBy(username);
        order.setUpdateTime(now);
        insertOrderWithRetry(order);
        log.info("订单创建 userId={} orderNo={} planCode={} amount={}", userId, order.getOrderNo(), selectedPlan.getPlanCode(), selectedPlan.getPriceAmount());
        return toOrderVO(order);
    }

    /**
     * 查询订单详情。
     *
     * @param userId  用户ID
     * @param orderNo 订单号
     * @return 订单视图对象
     */
    @Override
    public AiOrderVO detail(Long userId, String orderNo) {
        return toOrderVO(findOrder(userId, orderNo));
    }

    /**
     * 查询用户订单列表。
     *
     * @param userId 用户ID
     * @return 订单视图对象列表
     */
    @Override
    public List<AiOrderVO> myList(Long userId) {
        List<AiOrder> orders = aiOrderMapper.selectByUserId(userId);
        List<AiOrderVO> result = new ArrayList<>();
        if (orders == null) {
            return result;
        }
        for (AiOrder order : orders) {
            result.add(toOrderVO(order));
        }
        return result;
    }

    /**
     * Mock 支付（模拟支付成功回调处理）。
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param orderNo  订单号
     * @return 支付后的订单视图对象
     * @throws ServiceException 订单已支付
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiOrderVO mockPay(Long userId, String username, String orderNo) {
        AiOrder order = findOrder(userId, orderNo);
        if (ORDER_STATUS_PAID.equals(order.getOrderStatus())) {
            throw new ServiceException("订单已支付");
        }
        Date now = DateUtils.getNowDate();
        int durationMonths = resolvePlanDurationMonths(order.getPlanCode());
        Date expireTime = DateUtils.addMonths(now, durationMonths);
        int updated = aiOrderMapper.updatePaySuccess(order.getOrderId(), now, now, expireTime, username, now);
        if (updated == 0) {
            throw new ServiceException("订单已支付");
        }

        AiPaymentRecord record = new AiPaymentRecord();
        record.setOrderId(order.getOrderId());
        record.setOrderNo(order.getOrderNo());
        record.setUserId(userId);
        record.setChannelCode("MOCK");
        record.setTradeNo(order.getOrderNo() + "-PAY");
        record.setPayAmount(order.getAmount());
        record.setPayStatus(PAY_STATUS_PAID);
        record.setCallbackJson("{\"mock\":true}");
        record.setPaidTime(now);
        record.setCreateBy(username);
        record.setCreateTime(now);
        record.setUpdateBy(username);
        record.setUpdateTime(now);
        aiPaymentRecordMapper.insertAiPaymentRecord(record);

        aiEntitlementService.onOrderPaid(userId, username);
        order.setOrderStatus(ORDER_STATUS_PAID);
        order.setPayStatus(PAY_STATUS_PAID);
        order.setPaidTime(now);
        order.setEffectiveEndTime(expireTime);
        log.info("Mock支付成功 userId={} orderNo={} amount={} validMonths={}", userId, orderNo, order.getAmount(), durationMonths);
        return toOrderVO(order);
    }

    /**
     * 根据套餐编码解析有效月数。
     */
    private int resolvePlanDurationMonths(String planCode) {
        AiPlan plan = aiPlanMapper.selectByPlanCode(planCode);
        if (plan == null || plan.getPriceUnit() == null) {
            return 1;
        }
        return switch (plan.getPriceUnit().toUpperCase()) {
            case "YEAR" -> 12;
            case "QUARTER" -> 3;
            default -> 1;
        };
    }

    /**
     * 根据套餐编码查找可用套餐。
     *
     * @throws ServiceException 套餐不存在或已下架
     */
    private AiPlanVO resolvePlan(String planCode, Long userId) {
        for (AiPlanVO plan : aiEntitlementService.listAvailablePlans(userId)) {
            if (plan.getPlanCode().equalsIgnoreCase(planCode)) {
                return plan;
            }
        }
        throw new ServiceException("目标套餐不存在或已下架");
    }

    /**
     * 查询订单并校验用户权限。
     *
     * @throws ServiceException 订单不存在或无权限
     */
    private AiOrder findOrder(Long userId, String orderNo) {
        AiOrder order = aiOrderMapper.selectByOrderNoAndUserId(orderNo, userId);
        if (order == null) {
            throw new ServiceException("订单不存在或无权限访问");
        }
        return order;
    }

    /**
     * 生成订单号（AIE + 时间戳 + 用户ID后四位 + 四位随机段）。
     */
    private String generateOrderNo(Long userId, Date now) {
        return String.format(Locale.ROOT, "AIE%s%04d%04d",
                DateUtils.parseDateToStr("yyyyMMddHHmmss", now),
                userId % 10000,
                ThreadLocalRandom.current().nextInt(10000));
    }

    /**
     * 插入订单，命中 uk_order_no 冲突时重新生成订单号重试。
     */
    private void insertOrderWithRetry(AiOrder order) {
        for (int attempt = 1; ; attempt++) {
            try {
                aiOrderMapper.insertAiOrder(order);
                return;
            } catch (DuplicateKeyException ex) {
                if (attempt >= MAX_ORDER_NO_RETRY) {
                    throw ex;
                }
                String old = order.getOrderNo();
                order.setOrderNo(generateOrderNo(order.getUserId(), DateUtils.getNowDate()));
                log.warn("订单号冲突, 重试 attempt={} old={} new={}", attempt, old, order.getOrderNo());
            }
        }
    }

    /**
     * 序列化套餐快照为 JSON。
     */
    private String writeSnapshot(AiPlanVO plan) {
        try {
            return objectMapper.writeValueAsString(plan);
        } catch (Exception ex) {
            throw new ServiceException("订单快照写入失败");
        }
    }

    /**
     * 订单实体转视图对象。
     */
    private AiOrderVO toOrderVO(AiOrder order) {
        AiOrderVO vo = new AiOrderVO();
        vo.setOrderNo(order.getOrderNo());
        vo.setPlanCode(order.getPlanCode());
        vo.setPlanName(order.getPlanName());
        vo.setAmount(order.getAmount());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setPayStatus(order.getPayStatus());
        vo.setSourceScene(order.getSourceScene());
        vo.setReturnPath(order.getReturnPath());
        vo.setPaidTime(order.getPaidTime());
        vo.setEffectiveEndTime(order.getEffectiveEndTime());
        return vo;
    }
}
