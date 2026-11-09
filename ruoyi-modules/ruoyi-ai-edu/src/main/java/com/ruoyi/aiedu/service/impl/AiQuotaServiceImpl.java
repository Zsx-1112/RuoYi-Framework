package com.ruoyi.aiedu.service.impl;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.mapper.AiUserQuotaSnapshotMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.aiedu.util.AiEduUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * AI额度快照服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiQuotaServiceImpl implements IAiQuotaService {
    private static final int DEFAULT_QUESTION_QUOTA = 5;
    private static final int DEFAULT_LESSON_QUOTA = 3;
    private static final int DEFAULT_ESSAY_QUOTA = 3;
    private static final String PERIOD_MONTHLY = "MONTHLY";
    private static final String DEFAULT_OPERATOR = "system";
    private static final String QUOTA_UNIQUE_KEY = "uk_user_quota_period";

    @Autowired
    private AiUserQuotaSnapshotMapper quotaSnapshotMapper;

    @Autowired
    @Lazy
    private IAiEntitlementService aiEntitlementService;

    /**
     * 获取用户指定类型的额度快照，如果不存在则创建默认快照。
     *
     * @param userId    用户ID
     * @param quotaType 额度类型
     * @return 额度快照对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiUserQuotaSnapshot getQuotaSnapshot(Long userId, String quotaType) {
        validateUser(userId);
        String normalizedQuotaType = normalizeQuotaType(quotaType);
        Date periodStart = beginOfMonth();
        Date periodEnd = endOfMonth();
        Date currentTime = DateUtils.getNowDate();
        AiUserQuotaSnapshot snapshot = quotaSnapshotMapper.selectLatestByUserAndType(userId, normalizedQuotaType,
                currentTime);
        if (snapshot != null) {
            return normalizeSnapshot(snapshot, normalizedQuotaType);
        }
        return getOrCreateDefaultSnapshot(userId, normalizedQuotaType, periodStart, periodEnd);
    }

    /**
     * 断言用户指定类型的额度可用，如果额度不足则抛出异常。
     *
     * @param userId    用户ID
     * @param quotaType 额度类型
     * @param message   额度不足时的异常消息
     * @return 额度快照对象
     * @throws ServiceException 如果剩余额度不足
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiUserQuotaSnapshot assertQuotaAvailable(Long userId, String quotaType, String message) {
        AiUserQuotaSnapshot snapshot = getQuotaSnapshot(userId, quotaType);
        if (snapshot.getRemainCount() != null && snapshot.getRemainCount() <= 0) {
            throw new ServiceException(message);
        }
        return snapshot;
    }

    /**
     * 扣减用户指定类型的额度（原子操作）。
     *
     * @param userId    用户ID
     * @param quotaType 额度类型
     * @param operator  操作人
     * @return 扣减后的额度快照对象
     * @throws ServiceException 如果额度不足或扣减失败
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiUserQuotaSnapshot consumeQuota(Long userId, String quotaType, String operator) {
        AiUserQuotaSnapshot snapshot = getQuotaSnapshot(userId, quotaType);
        if (snapshot.getRemainCount() != null && snapshot.getRemainCount() <= 0) {
            throw new ServiceException("当前额度已用完，无法继续扣减");
        }
        Date now = DateUtils.getNowDate();
        int usedCount = safeValue(snapshot.getUsedCount()) + 1;
        int rows = quotaSnapshotMapper.consumeQuotaAtomic(snapshot.getSnapshotId(), usedCount, now,
                normalizeOperator(operator), now);
        if (rows == 0) {
            throw new ServiceException("当前额度已用完，无法继续扣减");
        }
        int remainCount = Math.max(safeValue(snapshot.getRemainCount()) - 1, 0);
        snapshot.setUsedCount(usedCount);
        snapshot.setRemainCount(remainCount);
        snapshot.setLastConsumeTime(now);
        snapshot.setUpdateBy(normalizeOperator(operator));
        snapshot.setUpdateTime(now);
        return snapshot;
    }

    /**
     * 同步用户指定类型的额度总量，重新计算剩余额度。
     *
     * @param userId     用户ID
     * @param quotaType  额度类型
     * @param quotaTotal 新的额度总量
     * @param operator   操作人
     * @return 同步后的额度快照对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiUserQuotaSnapshot syncQuotaSnapshot(Long userId, String quotaType, Integer quotaTotal, String operator) {
        AiUserQuotaSnapshot snapshot = getQuotaSnapshot(userId, quotaType);
        int safeQuotaTotal = Math.max(quotaTotal == null ? defaultQuota(quotaType) : quotaTotal, 0);
        int usedCount = safeValue(snapshot.getUsedCount());
        int remainCount = Math.max(safeQuotaTotal - usedCount, 0);
        Date now = DateUtils.getNowDate();
        quotaSnapshotMapper.updateSnapshotTotal(snapshot.getSnapshotId(), safeQuotaTotal, remainCount,
                normalizeOperator(operator), now);
        snapshot.setQuotaTotal(safeQuotaTotal);
        snapshot.setRemainCount(remainCount);
        snapshot.setUpdateBy(normalizeOperator(operator));
        snapshot.setUpdateTime(now);
        return snapshot;
    }

    /**
     * 查询用户当前月份的所有额度快照。
     *
     * @param userId 用户ID
     * @return 当前月份的额度快照列表
     */
    public List<AiUserQuotaSnapshot> listCurrentMonthSnapshots(Long userId) {
        validateUser(userId);
        return quotaSnapshotMapper.selectLatestByUser(userId, DateUtils.getNowDate());
    }

    /**
     * 获取或创建默认额度快照，处理并发重复创建的异常。
     *
     * @param userId      用户ID
     * @param quotaType   额度类型
     * @param periodStart 周期开始时间
     * @param periodEnd   周期结束时间
     * @return 额度快照对象
     */
    private AiUserQuotaSnapshot getOrCreateDefaultSnapshot(Long userId, String quotaType, Date periodStart, Date periodEnd) {
        try {
            return createDefaultSnapshot(userId, quotaType, periodStart, periodEnd);
        } catch (RuntimeException ex) {
            if (!isQuotaDuplicateException(ex)) {
                throw ex;
            }
            AiUserQuotaSnapshot snapshot = quotaSnapshotMapper.selectLatestByUserAndType(userId, quotaType,
                    DateUtils.getNowDate());
            if (snapshot != null) {
                return normalizeSnapshot(snapshot, quotaType);
            }
            throw ex;
        }
    }

    /**
     * 创建默认的额度快照。
     *
     * @param userId      用户ID
     * @param quotaType   额度类型
     * @param periodStart 周期开始时间
     * @param periodEnd   周期结束时间
     * @return 创建的额度快照对象
     */
    private AiUserQuotaSnapshot createDefaultSnapshot(Long userId, String quotaType, Date periodStart, Date periodEnd) {
        Date now = DateUtils.getNowDate();
        int quotaTotal = resolveQuotaTotal(userId, quotaType);
        AiUserQuotaSnapshot snapshot = new AiUserQuotaSnapshot();
        snapshot.setUserId(userId);
        snapshot.setQuotaType(quotaType);
        snapshot.setQuotaTotal(quotaTotal);
        snapshot.setUsedCount(0);
        snapshot.setRemainCount(quotaTotal);
        snapshot.setQuotaPeriod(PERIOD_MONTHLY);
        snapshot.setPeriodStart(periodStart);
        snapshot.setPeriodEnd(periodEnd);
        snapshot.setCreateBy(DEFAULT_OPERATOR);
        snapshot.setCreateTime(now);
        snapshot.setUpdateBy(DEFAULT_OPERATOR);
        snapshot.setUpdateTime(now);
        quotaSnapshotMapper.insertAiUserQuotaSnapshot(snapshot);
        return snapshot;
    }

    /**
     * 规范化额度快照，确保各字段值不为空且合理。
     *
     * @param snapshot  原始额度快照
     * @param quotaType 额度类型
     * @return 规范化后的额度快照
     */
    private AiUserQuotaSnapshot normalizeSnapshot(AiUserQuotaSnapshot snapshot, String quotaType) {
        int quotaTotal = snapshot.getQuotaTotal() == null ? resolveQuotaTotal(snapshot.getUserId(), quotaType) : snapshot.getQuotaTotal();
        int usedCount = Math.max(safeValue(snapshot.getUsedCount()), 0);
        int remainCount = snapshot.getRemainCount() == null ? Math.max(quotaTotal - usedCount, 0)
                : Math.max(snapshot.getRemainCount(), 0);
        snapshot.setQuotaType(quotaType);
        snapshot.setQuotaTotal(quotaTotal);
        snapshot.setUsedCount(usedCount);
        snapshot.setRemainCount(remainCount);
        return snapshot;
    }

    /**
     * 解析用户指定类型的额度总量，优先从权益服务获取。
     *
     * @param userId    用户ID
     * @param quotaType 额度类型
     * @return 额度总量
     */
    private int resolveQuotaTotal(Long userId, String quotaType) {
        if (aiEntitlementService == null) {
            return defaultQuota(quotaType);
        }
        Integer total = aiEntitlementService.resolveQuotaTotal(userId, quotaType);
        return total == null ? defaultQuota(quotaType) : total;
    }

    /**
     * 根据额度类型返回默认的额度总量。
     *
     * @param quotaType 额度类型
     * @return 默认额度总量
     */
    private int defaultQuota(String quotaType) {
        if (AiQuotaType.LESSON.equals(quotaType)) {
            return DEFAULT_LESSON_QUOTA;
        }
        if (AiQuotaType.ESSAY.equals(quotaType)) {
            return DEFAULT_ESSAY_QUOTA;
        }
        return DEFAULT_QUESTION_QUOTA;
    }

    /**
     * 安全获取整数值，避免空指针。
     *
     * @param value 可能为空的整数值
     * @return 非空整数值
     */
    private int safeValue(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * 校验用户ID不为空。
     *
     * @param userId 用户ID
     * @throws ServiceException 如果用户ID为空
     */
    private void validateUser(Long userId) {
        if (userId == null) {
            throw new ServiceException("用户信息不能为空");
        }
    }

    /**
     * 规范化额度类型字符串为标准值。
     *
     * @param quotaType 原始额度类型
     * @return 标准化的额度类型
     */
    private String normalizeQuotaType(String quotaType) {
        if (AiQuotaType.LESSON.equalsIgnoreCase(quotaType)) {
            return AiQuotaType.LESSON;
        }
        if (AiQuotaType.ESSAY.equalsIgnoreCase(quotaType)) {
            return AiQuotaType.ESSAY;
        }
        return AiQuotaType.QUESTION;
    }

    /**
     * 规范化操作人，如果为空则使用默认系统操作人。
     *
     * @param operator 原始操作人
     * @return 规范化后的操作人
     */
    private String normalizeOperator(String operator) {
        return operator == null || operator.trim().isEmpty() ? DEFAULT_OPERATOR : operator.trim();
    }

    /**
     * 判断异常是否为额度快照唯一键冲突异常。
     *
     * @param ex 运行时异常
     * @return 如果是重复键冲突异常返回 true
     */
    private boolean isQuotaDuplicateException(RuntimeException ex) {
        if (ex instanceof DuplicateKeyException) {
            return true;
        }
        if (!(ex instanceof DataIntegrityViolationException)) {
            return false;
        }
        Throwable cause = ex;
        while (cause != null) {
            if (cause instanceof SQLIntegrityConstraintViolationException && containsQuotaUniqueKey(cause.getMessage())) {
                return true;
            }
            if (containsQuotaUniqueKey(cause.getMessage())) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    /**
     * 判断异常消息中是否包含额度唯一键标识。
     *
     * @param message 异常消息
     * @return 如果包含唯一键标识返回 true
     */
    private boolean containsQuotaUniqueKey(String message) {
        return message != null && message.contains(QUOTA_UNIQUE_KEY);
    }

    /**
     * 获取当前月份的开始时间。
     *
     * @return 本月开始时间
     */
    private Date beginOfMonth() {
        return AiEduUtils.beginOfMonth();
    }

    /**
     * 获取当前月份的结束时间。
     *
     * @return 本月结束时间
     */
    private Date endOfMonth() {
        return AiEduUtils.endOfMonth();
    }
}
