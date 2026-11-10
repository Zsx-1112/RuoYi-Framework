package com.ruoyi.aiedu.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderItemType;
import com.ruoyi.aiedu.domain.AiOrderStatus;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.AiRefundRecord;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.mapper.AiRefundRecordMapper;
import com.ruoyi.aiedu.pay.AiChannelRefundResult;
import com.ruoyi.aiedu.pay.AiPayChannelRegistry;
import com.ruoyi.aiedu.pay.IAiPayChannel;
import com.ruoyi.aiedu.service.IAiAdminOrderService;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

@Service
public class AiAdminOrderServiceImpl implements IAiAdminOrderService {

    private static final Logger log = LoggerFactory.getLogger(AiAdminOrderServiceImpl.class);
    private static final int MAX_REFUND_NO_RETRY = 3;
    private static final String DEFAULT_REASON = "管理员退款";

    private final AiOrderMapper aiOrderMapper;
    private final AiPaymentRecordMapper aiPaymentRecordMapper;
    private final AiRefundRecordMapper refundRecordMapper;
    private final AiPayChannelRegistry channelRegistry;
    private final IAiEntitlementService entitlementService;
    private final IAiLessonPackageService lessonPackageService;
    private final TransactionTemplate transactionTemplate;

    public AiAdminOrderServiceImpl(AiOrderMapper aiOrderMapper,
                                   AiPaymentRecordMapper aiPaymentRecordMapper,
                                   AiRefundRecordMapper refundRecordMapper,
                                   AiPayChannelRegistry channelRegistry,
                                   IAiEntitlementService entitlementService,
                                   IAiLessonPackageService lessonPackageService,
                                   TransactionTemplate transactionTemplate) {
        this.aiOrderMapper = aiOrderMapper;
        this.aiPaymentRecordMapper = aiPaymentRecordMapper;
        this.refundRecordMapper = refundRecordMapper;
        this.channelRegistry = channelRegistry;
        this.entitlementService = entitlementService;
        this.lessonPackageService = lessonPackageService;
        this.transactionTemplate = transactionTemplate;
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
    public AiRefundRecord selectRefundByOrderNo(String orderNo) {
        return refundRecordMapper.selectByOrderNo(orderNo);
    }

    /**
     * 后台退款。
     *
     * <p>流程与事务边界：</p>
     * <ol>
     *   <li>校验订单必须已支付（退款前必须有收到的钱），已退款/退款中直接拒绝；</li>
     *   <li>先落一条 PROCESSING 退款流水（独立提交），保证渠道已退款时本地一定有账；</li>
     *   <li>调用渠道退款（网络动作不放在数据库事务里）；</li>
     *   <li>渠道成功后在事务内更新订单为已退款、流水置成功、按剩余生效订单重算权益；</li>
     *   <li>渠道失败则把流水置 FAILED，订单保持已支付，可由管理员重试。</li>
     * </ol>
     */
    @Override
    public AiRefundRecord refundOrder(String orderNo, String username) {
        AiOrder order = aiOrderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        if (AiOrderStatus.ORDER_REFUNDED.equals(order.getOrderStatus())
                || AiOrderStatus.PAY_REFUNDED.equals(order.getPayStatus())) {
            throw new ServiceException("订单已退款");
        }
        if (!AiOrderStatus.ORDER_PAID.equals(order.getOrderStatus())
                || !AiOrderStatus.PAY_PAID.equals(order.getPayStatus())) {
            throw new ServiceException("仅已支付订单可退款");
        }

        AiRefundRecord existing = refundRecordMapper.selectByOrderNo(orderNo);
        if (existing != null && !AiRefundRecord.STATUS_FAILED.equals(existing.getRefundStatus())) {
            throw new ServiceException("订单已存在退款记录（" + existing.getRefundStatus() + "），请勿重复退款");
        }

        // 课时包订单：钱退出去之前先确认课时还在，否则渠道退款成功后本地扣不回课时
        boolean lessonOrder = AiOrderItemType.isLessonPackage(order.getItemType());
        if (lessonOrder) {
            lessonPackageService.assertRefundable(order);
        }

        AiRefundRecord record = buildProcessingRecord(order, username, existing);
        persistProcessingRecord(record, existing);

        AiChannelRefundResult result;
        try {
            result = requestChannelRefund(order, record);
        } catch (Exception ex) {
            markFailed(record, username, ex);
            throw new ServiceException("渠道退款失败：" + ex.getMessage());
        }

        if (!result.settled()) {
            // 渠道只是受理（微信 PROCESSING）：订单保持已支付，等退款回调再落终态
            Date now = DateUtils.getNowDate();
            refundRecordMapper.updateRefundStatus(record.getRefundId(), AiRefundRecord.STATUS_PROCESSING,
                    result.channelRefundNo(), username, now);
            record.setRefundStatus(AiRefundRecord.STATUS_PROCESSING);
            record.setChannelRefundNo(result.channelRefundNo());
            record.setUpdateTime(now);
            log.warn("退款已提交渠道，等待回调 orderNo={} amount={} channel={} refundNo={} channelRefundNo={}",
                    orderNo, order.getAmount(), order.getPayChannel(), record.getRefundNo(),
                    result.channelRefundNo());
            return record;
        }

        completeRefund(order, record, result.channelRefundNo(), username);
        log.warn("订单退款完成 orderNo={} amount={} channel={} operator={}",
                orderNo, order.getAmount(), order.getPayChannel(), username);
        return record;
    }

    /**
     * 渠道退款：渠道未配置或不支持时仅 MOCK 渠道允许「本地退款」。
     */
    private AiChannelRefundResult requestChannelRefund(AiOrder order, AiRefundRecord record) {
        IAiPayChannel channel = channelRegistry.findEnabled(order.getPayChannel());
        if (channel == null) {
            if (order.getPayChannel() != null && !"MOCK".equalsIgnoreCase(order.getPayChannel())) {
                throw new ServiceException("支付渠道 " + order.getPayChannel() + " 当前不可用，无法自动退款");
            }
            // 模拟渠道没有真实资金流，本地退款即可
            return AiChannelRefundResult.settled(record.getRefundNo());
        }
        BigDecimal amount = order.getAmount() == null ? BigDecimal.ZERO : order.getAmount();
        return channel.refundOrder(order, record.getRefundNo(), amount, DEFAULT_REASON);
    }

    /**
     * 渠道退款成功后落库：订单置退款、流水置成功、重算权益（同一事务）。
     */
    private void completeRefund(AiOrder order, AiRefundRecord record, String channelRefundNo, String username) {
        Date now = DateUtils.getNowDate();
        transactionTemplate.executeWithoutResult(status -> {
            int updated = aiOrderMapper.updateOrderRefund(order.getOrderId(), username, now);
            if (updated == 0) {
                // 并发下已由回调或另一实例置为退款：渠道可能被重复调用，记录告警但不把成功退款改成失败
                log.error("退款时订单已是退款状态，请核对渠道是否重复退款 orderNo={} refundNo={}",
                        order.getOrderNo(), record.getRefundNo());
            }
            refundRecordMapper.updateRefundStatus(record.getRefundId(), AiRefundRecord.STATUS_SUCCESS,
                    channelRefundNo, username, now);
            if (AiOrderItemType.isLessonPackage(order.getItemType())) {
                try {
                    lessonPackageService.revokeForRefundedOrder(order, username);
                } catch (Exception ex) {
                    // 渠道退款已经发生，订单必须落为已退款；课时回冲失败留告警供人工对账
                    log.error("退款已完成但课时回冲失败 orderNo={} classId={} studentUserId={} lessons={} err={}",
                            order.getOrderNo(), order.getClassId(), order.getStudentUserId(),
                            order.getLessonCount(), ex.getMessage());
                }
            } else {
                entitlementService.onOrderRefunded(order.getUserId(), username);
            }
        });
        record.setRefundStatus(AiRefundRecord.STATUS_SUCCESS);
        record.setChannelRefundNo(channelRefundNo);
        record.setUpdateBy(username);
        record.setUpdateTime(now);
    }

    /**
     * 退款流水置失败（独立提交，不受后续异常影响）。
     */
    private void markFailed(AiRefundRecord record, String username, Exception ex) {
        log.error("渠道退款失败 orderNo={} refundNo={} err={}", record.getOrderNo(), record.getRefundNo(), ex.getMessage());
        try {
            refundRecordMapper.updateRefundStatus(record.getRefundId(), AiRefundRecord.STATUS_FAILED,
                    null, username, DateUtils.getNowDate());
        } catch (Exception updateEx) {
            log.error("退款流水置失败状态也失败了 refundNo={} err={}", record.getRefundNo(), updateEx.getMessage());
        }
        record.setRefundStatus(AiRefundRecord.STATUS_FAILED);
    }

    /**
     * 落一条 PROCESSING 退款流水（独立提交）。
     *
     * <p>失败过的流水直接复用同一行（改回 PROCESSING），既保留原始退款单号，
     * 也不会因为 uk_refund_order 无法插入第二行。新流水命中唯一键说明并发重复退款。</p>
     */
    private void persistProcessingRecord(AiRefundRecord record, AiRefundRecord existing) {
        if (existing != null) {
            refundRecordMapper.updateRefundStatus(existing.getRefundId(), AiRefundRecord.STATUS_PROCESSING,
                    null, record.getUpdateBy(), record.getUpdateTime());
            record.setRefundId(existing.getRefundId());
            record.setRefundNo(existing.getRefundNo());
            record.setCreateBy(existing.getCreateBy());
            record.setCreateTime(existing.getCreateTime());
            return;
        }
        for (int attempt = 1; ; attempt++) {
            try {
                refundRecordMapper.insertRefundRecord(record);
                return;
            } catch (DuplicateKeyException ex) {
                if (attempt >= MAX_REFUND_NO_RETRY) {
                    throw new ServiceException("订单已存在退款记录，请勿重复退款");
                }
                log.warn("退款流水插入冲突, 重试 attempt={} refundNo={}", attempt, record.getRefundNo());
                record.setRefundNo(generateRefundNo());
            }
        }
    }

    private AiRefundRecord buildProcessingRecord(AiOrder order, String username, AiRefundRecord existing) {
        Date now = DateUtils.getNowDate();
        AiRefundRecord record = new AiRefundRecord();
        record.setRefundNo(existing == null ? generateRefundNo() : existing.getRefundNo());
        record.setOrderId(order.getOrderId());
        record.setOrderNo(order.getOrderNo());
        record.setUserId(order.getUserId());
        record.setChannelCode(order.getPayChannel());
        record.setChannelRefundNo("");
        record.setRefundAmount(order.getAmount());
        record.setRefundStatus(AiRefundRecord.STATUS_PROCESSING);
        record.setRefundSource(AiRefundRecord.SOURCE_ADMIN);
        record.setReason(DEFAULT_REASON);
        record.setOperator(username);
        record.setCreateBy(username);
        record.setCreateTime(now);
        record.setUpdateBy(username);
        record.setUpdateTime(now);
        return record;
    }

    /**
     * 生成退款单号（AIR + 时间戳 + 四位随机段）。
     */
    private String generateRefundNo() {
        return String.format(Locale.ROOT, "AIR%s%04d",
                DateUtils.parseDateToStr("yyyyMMddHHmmss", DateUtils.getNowDate()),
                ThreadLocalRandom.current().nextInt(10000));
    }
}
