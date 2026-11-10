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
import com.ruoyi.aiedu.domain.AiClass;
import com.ruoyi.aiedu.domain.AiLessonPackage;
import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiOrderItemType;
import com.ruoyi.aiedu.domain.AiOrderStatus;
import com.ruoyi.aiedu.domain.AiPaymentRecord;
import com.ruoyi.aiedu.domain.dto.AiOrderCreateDTO;
import com.ruoyi.aiedu.domain.vo.AiOrderVO;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.aiedu.mapper.AiClassMapper;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPaymentRecordMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiLessonPackageService;
import com.ruoyi.aiedu.service.IAiOrderService;
import com.ruoyi.aiedu.service.IAiPayService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

@Service
public class AiOrderServiceImpl implements IAiOrderService {
    private static final Logger log = LoggerFactory.getLogger(AiOrderServiceImpl.class);
    private static final String ORDER_STATUS_CREATED = AiOrderStatus.ORDER_CREATED;
    private static final String ORDER_STATUS_PAID = AiOrderStatus.ORDER_PAID;
    private static final String ORDER_STATUS_CLOSED = AiOrderStatus.ORDER_CLOSED;
    private static final String ORDER_STATUS_CANCELLED = AiOrderStatus.ORDER_CANCELLED;
    private static final String PAY_STATUS_UNPAID = AiOrderStatus.PAY_UNPAID;
    private static final String PAY_STATUS_PAID = AiOrderStatus.PAY_PAID;
    private static final String PAY_STATUS_CLOSED = AiOrderStatus.PAY_CLOSED;
    private static final int MAX_ORDER_NO_RETRY = 3;
    /** 超时关单单批处理条数，避免一次性关闭过多订单拖长事务 */
    private static final int CLOSE_BATCH_SIZE = 200;

    @Autowired
    private AiOrderMapper aiOrderMapper;

    @Autowired
    private AiPaymentRecordMapper aiPaymentRecordMapper;

    @Autowired
    private IAiEntitlementService aiEntitlementService;

    @Autowired
    private IAiPayService aiPayService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IAiLessonPackageService lessonPackageService;

    @Autowired
    private AiClassMapper aiClassMapper;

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
        Date now = DateUtils.getNowDate();
        AiOrder order = new AiOrder();
        order.setOrderNo(generateOrderNo(userId, now));
        order.setUserId(userId);
        order.setOrderStatus(ORDER_STATUS_CREATED);
        order.setPayStatus(PAY_STATUS_UNPAID);
        // 不虚构 MOCK 渠道：用户没选渠道时留空，统一下单时再按可用渠道解析
        order.setPayChannel(dto.getPayChannel());
        order.setSourceScene(dto.getSourceScene());
        order.setReturnPath(dto.getReturnPath());
        order.setCreateBy(username);
        order.setCreateTime(now);
        order.setUpdateBy(username);
        order.setUpdateTime(now);

        if (AiOrderItemType.isLessonPackage(dto.getItemType())) {
            fillLessonPackageOrder(order, dto, userId);
        } else {
            fillMembershipOrder(order, dto, userId);
        }
        insertOrderWithRetry(order);
        log.info("订单创建 userId={} orderNo={} itemType={} planName={} amount={}", userId, order.getOrderNo(),
                order.getItemType(), order.getPlanName(), order.getAmount());
        return toOrderVO(order);
    }

    /**
     * 填充会员套餐订单。
     */
    private void fillMembershipOrder(AiOrder order, AiOrderCreateDTO dto, Long userId) {
        if (dto.getPlanCode() == null || dto.getPlanCode().isBlank()) {
            throw new ServiceException("请选择要开通的套餐");
        }
        AiPlanVO selectedPlan = resolvePlan(dto.getPlanCode(), userId);
        order.setItemType(AiOrderItemType.MEMBERSHIP);
        order.setPlanId(selectedPlan.getPlanId());
        order.setPlanCode(selectedPlan.getPlanCode());
        order.setPlanName(selectedPlan.getName());
        order.setAmount(selectedPlan.getPriceAmount());
        order.setLessonCount(0);
        order.setSnapshotJson(writeSnapshot(selectedPlan));
    }

    /**
     * 填充课时包订单。
     *
     * <p>下单时就锁定「哪个班、哪个学生的课时」：支付成功后直接按订单入账，
     * 不再依赖当时的班级成员状态，避免学生中途退班导致钱收了课时没到账。</p>
     */
    private void fillLessonPackageOrder(AiOrder order, AiOrderCreateDTO dto, Long userId) {
        Long studentUserId = dto.getStudentUserId() == null ? userId : dto.getStudentUserId();
        AiLessonPackage lessonPackage = lessonPackageService.resolvePurchasable(
                dto.getPackageId(), dto.getClassId(), studentUserId, userId);
        order.setItemType(AiOrderItemType.LESSON_PACKAGE);
        order.setPackageId(lessonPackage.getPackageId());
        // 复用 plan_code/plan_name 承载商品编码与名称，订单列表无需再回查商品表
        order.setPlanCode("LESSON_PACKAGE_" + lessonPackage.getPackageId());
        order.setPlanName(lessonPackage.getPackageName());
        order.setClassId(dto.getClassId());
        order.setStudentUserId(studentUserId);
        order.setLessonCount(lessonPackage.getLessonCount());
        order.setAmount(lessonPackage.getPriceAmount());
        order.setSnapshotJson(writeSnapshot(lessonPackage));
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
        if (ORDER_STATUS_PAID.equals(order.getOrderStatus()) || PAY_STATUS_PAID.equals(order.getPayStatus())) {
            throw new ServiceException("订单已支付");
        }
        if (!AiOrderStatus.isPayable(order.getOrderStatus(), order.getPayStatus())) {
            throw new ServiceException("订单已关闭，请重新下单");
        }
        Date now = DateUtils.getNowDate();
        boolean lessonOrder = AiOrderItemType.isLessonPackage(order.getItemType());
        int durationMonths = 0;
        Date effectiveStart = null;
        Date expireTime = null;
        if (!lessonOrder) {
            durationMonths = aiEntitlementService.resolvePlanDurationMonths(order.getPlanCode());
            // 同套餐续费从当前到期时间接续，首次开通/升级从当前时间开始
            effectiveStart = aiEntitlementService.resolveEffectiveStartTime(userId, order.getPlanCode());
            expireTime = DateUtils.addMonths(effectiveStart, durationMonths);
        }
        String tradeNo = order.getOrderNo() + "-PAY";
        int updated = aiOrderMapper.updatePaySuccessWithChannel(order.getOrderId(), "MOCK", tradeNo,
                now, effectiveStart, expireTime, username, now);
        if (updated == 0) {
            throw new ServiceException("订单已支付");
        }

        AiPaymentRecord record = new AiPaymentRecord();
        record.setOrderId(order.getOrderId());
        record.setOrderNo(order.getOrderNo());
        record.setUserId(userId);
        record.setChannelCode("MOCK");
        record.setTradeNo(tradeNo);
        record.setPayAmount(order.getAmount());
        record.setPayStatus(PAY_STATUS_PAID);
        record.setCallbackJson("{\"mock\":true}");
        record.setPaidTime(now);
        record.setCreateBy(username);
        record.setCreateTime(now);
        record.setUpdateBy(username);
        record.setUpdateTime(now);
        aiPaymentRecordMapper.insertAiPaymentRecord(record);

        if (lessonOrder) {
            // 课时包：按订单入账到班级课时账户，不触碰会员额度
            lessonPackageService.grantForPaidOrder(order);
        } else {
            aiEntitlementService.onOrderPaid(userId, username);
        }
        order.setOrderStatus(ORDER_STATUS_PAID);
        order.setPayStatus(PAY_STATUS_PAID);
        order.setPaidTime(now);
        order.setPayChannel("MOCK");
        order.setChannelTradeNo(tradeNo);
        order.setEffectiveStartTime(effectiveStart);
        order.setEffectiveEndTime(expireTime);
        log.info("Mock支付成功 userId={} orderNo={} amount={} validMonths={}", userId, orderNo, order.getAmount(), durationMonths);
        return toOrderVO(order);
    }

    /**
     * 用户取消未支付订单。
     *
     * <p>只有 {@code CREATED/UNPAID} 可取消；UPDATE 带状态守卫，
     * 并发下已被支付或已被超时任务关闭时返回 0 行，转成明确的业务提示。</p>
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param orderNo  订单号
     * @return 取消后的订单视图对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiOrderVO cancel(Long userId, String username, String orderNo) {
        AiOrder order = findOrder(userId, orderNo);
        if (PAY_STATUS_PAID.equals(order.getPayStatus())) {
            throw new ServiceException("订单已支付，无法取消");
        }
        if (!AiOrderStatus.isPayable(order.getOrderStatus(), order.getPayStatus())) {
            throw new ServiceException("订单已关闭，无需重复取消");
        }
        Date now = DateUtils.getNowDate();
        // 先尽力关闭渠道侧未支付单，避免本地已取消但渠道仍可支付
        aiPayService.closeChannelOrder(order);
        if (aiOrderMapper.closeUnpaidOrder(order.getOrderId(), ORDER_STATUS_CANCELLED, username, now) == 0) {
            throw new ServiceException("订单状态已变更，请刷新后重试");
        }
        order.setOrderStatus(ORDER_STATUS_CANCELLED);
        order.setPayStatus(PAY_STATUS_CLOSED);
        order.setUpdateBy(username);
        order.setUpdateTime(now);
        log.info("订单取消 userId={} orderNo={}", userId, orderNo);
        return toOrderVO(order);
    }

    /**
     * 关闭超时未支付订单。
     *
     * <p>分批处理，单条 UPDATE 带状态守卫，多实例并发执行也不会重复关闭。
     * 每轮返回关闭条数，调用方据此判断是否还有剩余订单可继续处理。</p>
     *
     * @param timeoutMinutes 超时分钟数
     * @return 本次关闭的订单数
     */
    @Override
    public int closeExpiredOrders(long timeoutMinutes) {
        long minutes = timeoutMinutes > 0 ? timeoutMinutes : 30L;
        Date now = DateUtils.getNowDate();
        Date deadline = new Date(now.getTime() - minutes * 60_000L);
        List<AiOrder> expired = aiOrderMapper.selectExpiredUnpaidOrders(deadline, CLOSE_BATCH_SIZE);
        if (expired == null || expired.isEmpty()) {
            return 0;
        }
        int closed = 0;
        for (AiOrder order : expired) {
            try {
                aiPayService.closeChannelOrder(order);
                if (aiOrderMapper.closeUnpaidOrder(order.getOrderId(), ORDER_STATUS_CLOSED, "system", now) > 0) {
                    closed++;
                }
            } catch (Exception ex) {
                // 单条失败不影响其余订单，下一轮会再次尝试
                log.warn("超时关单失败 orderNo={} err={}", order.getOrderNo(), ex.getMessage());
            }
        }
        if (closed > 0) {
            log.info("超时关单完成 minutes={} scanned={} closed={}", minutes, expired.size(), closed);
        }
        return closed;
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
     * 序列化商品快照为 JSON（套餐或课时包）。
     */
    private String writeSnapshot(Object product) {
        try {
            return objectMapper.writeValueAsString(product);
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
        vo.setItemType(order.getItemType() == null ? AiOrderItemType.MEMBERSHIP : order.getItemType());
        vo.setPackageId(order.getPackageId());
        vo.setClassId(order.getClassId());
        vo.setClassName(resolveClassName(order.getClassId()));
        vo.setStudentUserId(order.getStudentUserId());
        vo.setLessonCount(order.getLessonCount() == null ? 0 : order.getLessonCount());
        vo.setAmount(order.getAmount());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setPayStatus(order.getPayStatus());
        vo.setPayChannel(order.getPayChannel());
        vo.setChannelTradeNo(order.getChannelTradeNo());
        vo.setSourceScene(order.getSourceScene());
        vo.setReturnPath(order.getReturnPath());
        vo.setPaidTime(order.getPaidTime());
        vo.setEffectiveStartTime(order.getEffectiveStartTime());
        vo.setEffectiveEndTime(order.getEffectiveEndTime());
        vo.setCreateTime(order.getCreateTime());
        return vo;
    }

    /**
     * 课时包订单展示用的班级名称。
     */
    private String resolveClassName(Long classId) {
        if (classId == null) {
            return null;
        }
        AiClass clazz = aiClassMapper.selectByClassId(classId);
        return clazz == null ? null : clazz.getClassName();
    }
}
