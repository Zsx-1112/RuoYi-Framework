package com.ruoyi.aiedu.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aiedu.config.AiPayProperties;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderItemType;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.domain.dto.AiPayCallbackDTO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.mapper.AiRefundRecordMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.aiedu.service.IAiPayCallbackService;
import com.ruoyi.aiedu.util.AiPaySignUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
public class AiPayCallbackServiceImpl implements IAiPayCallbackService {

    private static final Logger log = LoggerFactory.getLogger(AiPayCallbackServiceImpl.class);
    private static final String NONCE_KEY = "aiedu:pay:nonce:";
    private static final String SYSTEM_OPERATOR = "system";

    @Autowired
    private AiOrderMapper orderMapper;
    @Autowired
    private AiPaymentRecordMapper payRecordMapper;
    @Autowired
    private IAiEntitlementService entitlementService;
    @Autowired
    private AiPayProperties payProperties;
    @Autowired
    private StringRedisTemplate redis;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private AiRefundRecordMapper refundRecordMapper;
    @Autowired
    private IAiLessonPackageService lessonPackageService;

    /**
     * 处理支付回调（验签、幂等、订单更新、权益同步）。
     *
     * @param dto 支付回调参数
     * @return true 处理成功
     * @throws ServiceException 订单不存在、金额不一致、签名失败等
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handle(AiPayCallbackDTO dto) {
        verifySign(dto);
        return handleVerified(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleVerified(AiPayCallbackDTO dto) {
        AiOrder order = orderMapper.selectByOrderNo(dto.getOrderNo());
        if (order == null) {
            throw new ServiceException("订单不存在: " + dto.getOrderNo());
        }
        if (dto.getPayAmount() != null
                && dto.getPayAmount().compareTo(order.getAmount()) != 0) {
            throw new ServiceException("支付金额与订单金额不一致");
        }
        boolean isSuccess = "SUCCESS".equalsIgnoreCase(dto.getPayStatus());
        boolean isRefundLike = "REFUND".equalsIgnoreCase(dto.getPayStatus())
                || "CLOSED".equalsIgnoreCase(dto.getPayStatus());
        boolean isRefundFailed = "REFUND_FAILED".equalsIgnoreCase(dto.getPayStatus());
        boolean alreadyPaid = isSuccess && "PAID".equals(order.getPayStatus());
        if (!consumeNonce(dto)) {
            log.info("支付回调重复触发, orderNo={}, tradeNo={}", dto.getOrderNo(), dto.getTradeNo());
            if (alreadyPaid) {
                return true;
            }
            throw new ServiceException("支付回调重复触发");
        }
        registerNonceReleaseOnRollback(dto);

        try {
            AiPaymentRecord record = new AiPaymentRecord();
            record.setOrderId(order.getOrderId());
            record.setOrderNo(order.getOrderNo());
            record.setUserId(order.getUserId());
            record.setChannelCode(dto.getChannelCode());
            record.setTradeNo(dto.getTradeNo());
            record.setPayAmount(dto.getPayAmount());
            record.setPayStatus(dto.getPayStatus());
            record.setCallbackJson(safeJson(dto));
            record.setPaidTime(DateUtils.getNowDate());
            record.setCreateBy(SYSTEM_OPERATOR);
            record.setCreateTime(DateUtils.getNowDate());
            record.setUpdateBy(SYSTEM_OPERATOR);
            record.setUpdateTime(DateUtils.getNowDate());
            payRecordMapper.insertAiPaymentRecord(record);
        } catch (DuplicateKeyException ex) {
            log.warn("支付记录重复, 视为幂等成功: {}", ex.getMessage());
        }

        if (isSuccess) {
            if (!alreadyPaid) {
                Date now = DateUtils.getNowDate();
                boolean lessonOrder = AiOrderItemType.isLessonPackage(order.getItemType());
                int durationMonths = 0;
                Date effectiveStart = null;
                Date effectiveEnd = null;
                if (!lessonOrder) {
                    durationMonths = entitlementService.resolvePlanDurationMonths(order.getPlanCode());
                    // 同套餐续费从当前到期时间接续；首次开通/升级从当前时间开始
                    effectiveStart = entitlementService.resolveEffectiveStartTime(order.getUserId(), order.getPlanCode());
                    effectiveEnd = addMonths(effectiveStart, durationMonths);
                }
                int updated = orderMapper.updatePaySuccessWithChannel(order.getOrderId(),
                        dto.getChannelCode(), dto.getTradeNo(),
                        now, effectiveStart, effectiveEnd, SYSTEM_OPERATOR, now);
                if (updated == 0) {
                    log.info("订单已支付, 跳过重复授权 userId={} orderNo={}", order.getUserId(), order.getOrderNo());
                    return true;
                }
                if (lessonOrder) {
                    // 课时包：按订单把课时充入班级账户，不参与会员额度
                    lessonPackageService.grantForPaidOrder(order);
                } else {
                    entitlementService.onOrderPaid(order.getUserId(), SYSTEM_OPERATOR);
                }
                log.info("支付回调成功 userId={} orderNo={} itemType={} amount={} channel={} validMonths={}",
                        order.getUserId(), order.getOrderNo(), order.getItemType(), order.getAmount(),
                        dto.getChannelCode(), durationMonths);
            } else {
                log.info("支付回调已处理, 跳过重复授权 userId={} orderNo={}", order.getUserId(), order.getOrderNo());
            }
        } else if (isRefundLike) {
            handleChannelRefund(order, dto);
        } else if (isRefundFailed) {
            handleRefundFailed(dto);
        } else {
            // 未知状态仅留痕，不改变订单与权益，避免被伪造状态驱动
            log.warn("支付回调未知状态, 忽略 payStatus={} orderNo={}", dto.getPayStatus(), dto.getOrderNo());
        }
        return true;
    }

    /**
     * 处理渠道侧退款/关单回调：回收已发放的权益与订单状态。
     * <p>
     * 此前 handle() 只处理 SUCCESS，REFUND/CLOSED 会插入支付流水但不改订单状态、
     * 不回收权益，导致渠道已退款而本地订单仍为 PAID，用户继续持有付费套餐。
     *
     * @param order 本地订单
     * @param dto   回调参数
     */
    private void handleChannelRefund(AiOrder order, AiPayCallbackDTO dto) {
        if (!"PAID".equals(order.getPayStatus())) {
            // 订单本就未支付（如超时关单），无需回收任何东西
            log.info("退款/关单回调, 订单未支付无需回收 orderNo={} payStatus={} orderPayStatus={}",
                    order.getOrderNo(), dto.getPayStatus(), order.getPayStatus());
            return;
        }
        int updated = orderMapper.updateOrderRefund(order.getOrderId(), SYSTEM_OPERATOR, DateUtils.getNowDate());
        if (updated == 0) {
            log.info("订单已退款, 跳过重复回收 orderNo={}", order.getOrderNo());
            return;
        }
        recordChannelRefund(order, dto);
        if (AiOrderItemType.isLessonPackage(order.getItemType())) {
            // 渠道侧退款不受本地「课时已消耗」限制：钱已经退了，课时必须回冲；
            // 余额不足时只留告警，交由人工对账，不能让已经发生的退款回滚。
            try {
                lessonPackageService.revokeForRefundedOrder(order, SYSTEM_OPERATOR);
            } catch (Exception ex) {
                log.error("渠道退款后课时回冲失败，请人工核对 orderNo={} classId={} studentUserId={} lessons={} err={}",
                        order.getOrderNo(), order.getClassId(), order.getStudentUserId(),
                        order.getLessonCount(), ex.getMessage());
            }
        } else {
            entitlementService.onOrderRefunded(order.getUserId(), SYSTEM_OPERATOR);
        }
        log.warn("渠道退款/关单已回收权益 userId={} orderNo={} itemType={} amount={} channel={} payStatus={}",
                order.getUserId(), order.getOrderNo(), order.getItemType(), order.getAmount(),
                dto.getChannelCode(), dto.getPayStatus());
    }

    /**
     * 渠道退款失败（微信 REFUND.ABNORMAL / REFUND.CLOSED）：钱没退出去，订单必须保持已支付。
     *
     * <p>此前这类事件被当作未知状态忽略，退款流水会永远停在 PROCESSING，
     * 管理员既看不到失败也无法重试。</p>
     *
     * @param dto 回调参数
     */
    private void handleRefundFailed(AiPayCallbackDTO dto) {
        AiRefundRecord record = refundRecordMapper.selectByOrderNo(dto.getOrderNo());
        if (record == null) {
            log.error("渠道退款失败回调，但本地无退款流水 orderNo={} tradeNo={}",
                    dto.getOrderNo(), dto.getTradeNo());
            return;
        }
        if (!AiRefundRecord.STATUS_PROCESSING.equals(record.getRefundStatus())) {
            log.info("退款流水已终结，忽略失败回调 orderNo={} status={}",
                    dto.getOrderNo(), record.getRefundStatus());
            return;
        }
        refundRecordMapper.updateRefundStatus(record.getRefundId(), AiRefundRecord.STATUS_FAILED,
                dto.getTradeNo(), SYSTEM_OPERATOR, DateUtils.getNowDate());
        log.error("渠道退款失败，订单保持已支付，请人工处理 orderNo={} refundNo={} tradeNo={}",
                dto.getOrderNo(), record.getRefundNo(), dto.getTradeNo());
    }

    /**
     * 渠道侧发起的退款/关单也要落退款流水，否则后台退款列表与对账看不到这笔钱。
     *
     * <p>订单号唯一，若后台已发起过退款流水则复用该行并补登渠道退款单号。</p>
     */
    private void recordChannelRefund(AiOrder order, AiPayCallbackDTO dto) {
        Date now = DateUtils.getNowDate();
        try {
            AiRefundRecord existing = refundRecordMapper.selectByOrderNo(order.getOrderNo());
            if (existing != null) {
                if (!AiRefundRecord.STATUS_SUCCESS.equals(existing.getRefundStatus())) {
                    refundRecordMapper.updateRefundStatus(existing.getRefundId(), AiRefundRecord.STATUS_SUCCESS,
                            dto.getTradeNo(), SYSTEM_OPERATOR, now);
                }
                return;
            }
            AiRefundRecord record = new AiRefundRecord();
            record.setRefundNo(generateRefundNo());
            record.setOrderId(order.getOrderId());
            record.setOrderNo(order.getOrderNo());
            record.setUserId(order.getUserId());
            record.setChannelCode(dto.getChannelCode());
            record.setChannelRefundNo(dto.getTradeNo());
            record.setRefundAmount(order.getAmount());
            record.setRefundStatus(AiRefundRecord.STATUS_SUCCESS);
            record.setRefundSource(AiRefundRecord.SOURCE_CHANNEL);
            record.setReason("渠道退款回调：" + dto.getPayStatus());
            record.setOperator(SYSTEM_OPERATOR);
            record.setCreateBy(SYSTEM_OPERATOR);
            record.setCreateTime(now);
            record.setUpdateBy(SYSTEM_OPERATOR);
            record.setUpdateTime(now);
            refundRecordMapper.insertRefundRecord(record);
        } catch (DuplicateKeyException ex) {
            log.info("退款流水已存在，跳过重复写入 orderNo={}", order.getOrderNo());
        }
    }

    /**
     * 生成退款单号（AIR + 时间戳 + 四位随机段）。
     */
    private String generateRefundNo() {
        return String.format(Locale.ROOT, "AIR%s%04d",
                DateUtils.parseDateToStr("yyyyMMddHHmmss", DateUtils.getNowDate()),
                ThreadLocalRandom.current().nextInt(10000));
    }

    /**
     * 日期加上指定月数。
     */
    private static Date addMonths(Date source, int months) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTime(source);
        calendar.add(java.util.Calendar.MONTH, months);
        return calendar.getTime();
    }

    /**
     * 校验回调签名（防篡改 + 防重放）。
     *
     * @throws ServiceException 时间戳过期或签名不匹配
     */
    private void verifySign(AiPayCallbackDTO dto) {
        long ts;
        try {
            ts = Long.parseLong(dto.getTimestamp());
        } catch (NumberFormatException e) {
            throw new ServiceException("时间戳格式错误");
        }
        if (Math.abs(Instant.now().getEpochSecond() - ts) > payProperties.getTimestampTolerance()) {
            throw new ServiceException("回调已过期");
        }

        Map<String, String> sorted = new TreeMap<>();
        sorted.put("orderNo", dto.getOrderNo());
        sorted.put("channelCode", dto.getChannelCode());
        sorted.put("tradeNo", dto.getTradeNo());
        sorted.put("payStatus", dto.getPayStatus());
        sorted.put("payAmount", dto.getPayAmount() == null ? "" : dto.getPayAmount().toPlainString());
        sorted.put("timestamp", dto.getTimestamp());
        String secret = payProperties.getChannelSecret().get(dto.getChannelCode());
        if (!StringUtils.hasText(secret)) {
            throw new ServiceException("渠道密钥未配置: " + dto.getChannelCode());
        }
        if (!AiPaySignUtils.verify(sorted, secret, dto.getSign())) {
            throw new ServiceException("签名校验失败");
        }
    }

    /**
     * 消费 nonce 防止重复回调。
     */
    private boolean consumeNonce(AiPayCallbackDTO dto) {
        String key = nonceKey(dto);
        Boolean first = redis.opsForValue()
                .setIfAbsent(key, "1", payProperties.getTimestampTolerance(), TimeUnit.SECONDS);
        return Boolean.TRUE.equals(first);
    }

    private String nonceKey(AiPayCallbackDTO dto) {
        // 纳入 payStatus：退款回调可能复用原支付 tradeNo，
        // 若不区分状态会被 SUCCESS 的 nonce 判为重复回调而丢失
        return NONCE_KEY + dto.getChannelCode() + ":" + dto.getOrderNo()
                + ":" + dto.getTradeNo() + ":" + String.valueOf(dto.getPayStatus()).toUpperCase();
    }

    /**
     * 事务回滚时释放 nonce，保证渠道方重试的合法回调仍可被处理（防重放 TTL 内始终有效）。
     */
    private void registerNonceReleaseOnRollback(AiPayCallbackDTO dto) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        String key = nonceKey(dto);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != TransactionSynchronization.STATUS_COMMITTED) {
                    redis.delete(key);
                    log.info("事务回滚, 释放支付回调 nonce, orderNo={}", dto.getOrderNo());
                }
            }
        });
    }

    /**
     * 安全序列化回调参数为 JSON。
     */
    private String safeJson(AiPayCallbackDTO dto) {
        try {
            return objectMapper.writeValueAsString(dto);
        } catch (Exception ex) {
            return dto.toString();
        }
    }
}
