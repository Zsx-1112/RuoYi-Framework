package com.ruoyi.aiedu.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.AiPlanRight;
import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPlanMapper;
import com.ruoyi.aiedu.mapper.AiPlanRightMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

/**
 * AI 商业权益服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiEntitlementServiceImpl implements IAiEntitlementService {
    private static final String FREE_PLAN_CODE = "FREE";
    private static final String EXPORT_QUESTION = "EXPORT_QUESTION";
    private static final String EXPORT_ESSAY = "EXPORT_ESSAY";
    private static final String QUOTA_QUESTION = "QUESTION_MONTHLY_QUOTA";
    private static final String QUOTA_LESSON = "LESSON_MONTHLY_QUOTA";
    private static final String QUOTA_ESSAY = "ESSAY_MONTHLY_QUOTA";

    /**
     * 请求级缓存的属性 key：套餐与权益属于后台配置，用户当前套餐在订单支付/退款时显式失效。
     */
    private static final String REQUEST_CACHE_ATTR = AiEntitlementServiceImpl.class.getName() + ".requestCache";

    @Autowired
    private AiPlanMapper aiPlanMapper;

    @Autowired
    private AiPlanRightMapper aiPlanRightMapper;

    @Autowired
    private AiOrderMapper aiOrderMapper;

    @Autowired
    private IAiQuotaService aiQuotaService;

    /**
     * 查询用户当前生效的套餐信息。
     *
     * @param userId 用户ID
     * @return 套餐视图对象
     */
    @Override
    public AiPlanVO resolveCurrentPlan(Long userId) {
        AiPlan plan = resolveCurrentPlanEntity(userId);
        return toPlanVO(plan, resolveRights(plan.getPlanId()), true);
    }

    /**
     * 查询所有可开通的套餐列表，并标注当前生效套餐。
     *
     * @param userId 用户ID
     * @return 套餐视图对象列表
     */
    @Override
    public List<AiPlanVO> listAvailablePlans(Long userId) {
        RequestCache cache = cache();
        AiPlan currentPlan = resolveCurrentPlanEntity(userId);
        List<AiPlan> plans = cache.enabledPlans;
        if (plans == null) {
            List<AiPlan> loaded = aiPlanMapper.selectEnabledPlans();
            plans = loaded == null ? Collections.emptyList() : loaded;
            cache.enabledPlans = plans;
        }
        if (plans.isEmpty()) {
            return Collections.singletonList(
                    toPlanVO(currentPlan, resolveRights(currentPlan.getPlanId(), cache), true));
        }
        // 一次查回全部套餐权益，避免逐套餐 N+1
        Map<Long, List<AiPlanRight>> rightsByPlan = resolveRightsFor(plans, cache);
        List<AiPlanVO> result = new ArrayList<>(plans.size());
        for (AiPlan plan : plans) {
            List<AiPlanRight> rights = plan.getPlanId() == null
                    ? Collections.emptyList()
                    : rightsByPlan.getOrDefault(plan.getPlanId(), Collections.emptyList());
            result.add(toPlanVO(plan, rights, Objects.equals(plan.getPlanCode(), currentPlan.getPlanCode())));
        }
        return result;
    }

    /**
     * 查询用户当前套餐的到期时间。
     *
     * @param userId 用户ID
     * @return 到期时间（免费用户返回 null）
     */
    @Override
    public Date resolveExpireTime(Long userId) {
        AiOrder order = resolveActiveOrder(userId);
        return order == null ? null : order.getEffectiveEndTime();
    }

    /**
     * 构建用户当前权益摘要（各额度剩余次数 + 导出能力）。
     *
     * @param userId 用户ID
     * @return 权益摘要文本列表
     */
    @Override
    public List<String> buildRightsSummary(Long userId) {
        RequestCache cache = cache();
        // 套餐与权益只解析一次，不再随每个权益判断重复查库
        List<AiPlanRight> rights = resolveRights(resolveCurrentPlanEntity(userId).getPlanId(), cache);
        List<String> summary = new ArrayList<>();
        summary.add(String.format(Locale.ROOT, "AI出题剩余 %d 次", getQuotaSnapshot(userId, AiQuotaType.QUESTION).getRemainCount()));
        summary.add(String.format(Locale.ROOT, "AI备课剩余 %d 次", getQuotaSnapshot(userId, AiQuotaType.LESSON).getRemainCount()));
        summary.add(String.format(Locale.ROOT, "作文批改剩余 %d 次", getQuotaSnapshot(userId, AiQuotaType.ESSAY).getRemainCount()));
        if (hasRight(rights, EXPORT_QUESTION)) {
            summary.add("支持题目导出");
        }
        if (hasRight(rights, EXPORT_ESSAY)) {
            summary.add("支持作文导出");
        }
        return summary;
    }

    /**
     * 构建升级引导提示文案。
     *
     * @param userId 用户ID
     * @return 升级提示文本列表
     */
    @Override
    public List<String> buildUpgradeHints(Long userId) {
        AiPlanVO currentPlan = resolveCurrentPlan(userId);
        if (FREE_PLAN_CODE.equalsIgnoreCase(currentPlan.getPlanCode())) {
            return Arrays.asList("升级后可解锁更高额度与专业导出", "升级后可在结果页直接导出教师版与家长版内容");
        }
        return Collections.singletonList("升级到更高版本可获得更大配额与机构协同能力");
    }

    /**
     * 构建场景化提示文案（当前套餐备课/出题剩余次数）。
     *
     * @param userId 用户ID
     * @return 场景提示文本列表
     */
    @Override
    public List<String> buildScenarioTips(Long userId) {
        AiUserQuotaSnapshot lessonSnapshot = getQuotaSnapshot(userId, AiQuotaType.LESSON);
        AiUserQuotaSnapshot questionSnapshot = getQuotaSnapshot(userId, AiQuotaType.QUESTION);
        return Arrays.asList(
                String.format(Locale.ROOT, "当前套餐支持 %d 次 AI 备课", lessonSnapshot.getRemainCount()),
                String.format(Locale.ROOT, "当前套餐剩余 %d 次 AI 出题", questionSnapshot.getRemainCount()));
    }

    /**
     * 解析推荐的升级套餐编码（免费用户推荐 PRO）。
     *
     * @param userId 用户ID
     * @return 套餐编码
     */
    @Override
    public String resolveRecommendedPlanCode(Long userId) {
        AiPlanVO currentPlan = resolveCurrentPlan(userId);
        if (FREE_PLAN_CODE.equalsIgnoreCase(currentPlan.getPlanCode())) {
            return "PRO";
        }
        return currentPlan.getPlanCode();
    }

    /**
     * 构建当前套餐的概要描述文案。
     *
     * @param userId 用户ID
     * @return 套餐概要描述
     */
    @Override
    public String buildCurrentPlanSummary(Long userId) {
        AiPlanVO currentPlan = resolveCurrentPlan(userId);
        if (FREE_PLAN_CODE.equalsIgnoreCase(currentPlan.getPlanCode())) {
            return "当前为免费体验版，可升级解锁更高配额、导出能力与会员专属功能。";
        }
        return String.format(Locale.ROOT, "%s已生效，可继续升级获取更高额度与组织协同能力。", currentPlan.getName());
    }

    /**
     * 查询用户指定额度类型的快照。
     *
     * @param userId    用户ID
     * @param quotaType 额度类型
     * @return 额度快照对象
     */
    @Override
    public AiUserQuotaSnapshot getQuotaSnapshot(Long userId, String quotaType) {
        return aiQuotaService.getQuotaSnapshot(userId, quotaType);
    }

    /**
     * 解析用户指定额度的总配额数。
     *
     * @param userId    用户ID
     * @param quotaType 额度类型
     * @return 总配额数
     */
    @Override
    public Integer resolveQuotaTotal(Long userId, String quotaType) {
        RequestCache cache = cache();
        AiPlan plan = resolveCurrentPlanEntity(userId);
        return parseIntegerRight(resolveRights(plan.getPlanId(), cache), quotaRightCode(quotaType),
                defaultQuota(quotaType));
    }

    /**
     * 判断用户是否拥有指定权益。
     *
     * @param userId    用户ID
     * @param rightCode 权益编码
     * @return true 为拥有该权益
     */
    @Override
    public boolean hasRight(Long userId, String rightCode) {
        RequestCache cache = cache();
        AiPlan plan = resolveCurrentPlanEntity(userId);
        return hasRight(resolveRights(plan.getPlanId(), cache), rightCode);
    }

    /**
     * 校验用户是否拥有指定导出权益，不满足则抛异常。
     *
     * @param userId    用户ID
     * @param rightCode 权益编码
     * @throws ServiceException 无导出权限
     */
    @Override
    public void checkExportRight(Long userId, String rightCode) {
        if (!hasRight(userId, rightCode)) {
            throw new ServiceException("当前套餐暂不支持该导出能力，请升级后重试");
        }
    }

    /**
     * 订单支付成功后的处理：同步各额度快照为套餐配额。
     *
     * @param userId   用户ID
     * @param operator 操作人
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderPaid(Long userId, String operator) {
        syncQuotasFromCurrentPlan(userId, operator);
    }

    /**
     * 订单退款/关闭后的处理：按仍生效的订单重算权益。
     *
     * <p>调用方需先更新订单状态，再调用本方法；此时被退款订单已不在
     * {@code selectLatestActivePaidOrderByUserId} 的结果中，若用户还有其它生效订单，
     * 额度会按其套餐重算；一个都没有时才回到免费版额度。</p>
     *
     * @param userId   用户ID
     * @param operator 操作人
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onOrderRefunded(Long userId, String operator) {
        syncQuotasFromCurrentPlan(userId, operator);
    }

    /**
     * 计算购买指定套餐的生效开始时间。
     *
     * @param userId   用户ID
     * @param planCode 套餐编码
     * @return 生效开始时间
     */
    @Override
    public Date resolveEffectiveStartTime(Long userId, String planCode) {
        AiOrder active = resolveActiveOrder(userId);
        if (active != null && active.getEffectiveEndTime() != null && planCode != null
                && planCode.equalsIgnoreCase(active.getPlanCode())) {
            // 同套餐续费：从当前到期时间接续，避免提前续费丢失剩余天数
            return active.getEffectiveEndTime();
        }
        return DateUtils.getNowDate();
    }

    /**
     * 解析套餐的计费周期月数。
     *
     * @param planCode 套餐编码
     * @return 月数
     */
    @Override
    public int resolvePlanDurationMonths(String planCode) {
        AiPlan plan = planCode == null ? null : aiPlanMapper.selectByPlanCode(planCode);
        if (plan == null || plan.getPriceUnit() == null) {
            return 1;
        }
        return switch (plan.getPriceUnit().toUpperCase(Locale.ROOT)) {
            case "YEAR" -> 12;
            case "QUARTER" -> 3;
            default -> 1;
        };
    }

    /**
     * 按当前生效套餐同步三类额度快照。
     *
     * <p>支付与退款共用：先失效请求内缓存，再按最新的生效订单解析套餐。
     * 退款时订单状态已被调用方更新，因此这里取到的是「剩余仍生效的套餐」。</p>
     */
    private void syncQuotasFromCurrentPlan(Long userId, String operator) {
        RequestCache cache = cache();
        // 丢弃该用户本请求内的套餐解析缓存，重新按最新订单解析
        cache.currentPlanByUser.remove(userId);
        List<AiPlanRight> rights = resolveRights(resolveCurrentPlanEntity(userId, cache).getPlanId(), cache);
        aiQuotaService.syncQuotaSnapshot(userId, AiQuotaType.QUESTION,
                parseIntegerRight(rights, quotaRightCode(AiQuotaType.QUESTION), defaultQuota(AiQuotaType.QUESTION)),
                operator);
        aiQuotaService.syncQuotaSnapshot(userId, AiQuotaType.LESSON,
                parseIntegerRight(rights, quotaRightCode(AiQuotaType.LESSON), defaultQuota(AiQuotaType.LESSON)),
                operator);
        aiQuotaService.syncQuotaSnapshot(userId, AiQuotaType.ESSAY,
                parseIntegerRight(rights, quotaRightCode(AiQuotaType.ESSAY), defaultQuota(AiQuotaType.ESSAY)),
                operator);
    }

    /**
     * 查询用户最新一条生效的已支付订单。
     *
     * @param userId 用户ID
     * @return 生效订单，无则返回 null
     */
    private AiOrder resolveActiveOrder(Long userId) {
        return aiOrderMapper.selectLatestActivePaidOrderByUserId(userId, DateUtils.getNowDate());
    }

    /**
     * 解析用户当前生效套餐实体（无有效订单时返回免费套餐）。
     *
     * @param userId 用户ID
     * @return 套餐实体
     * @throws ServiceException 套餐配置不存在
     */
    private AiPlan resolveCurrentPlanEntity(Long userId) {
        return resolveCurrentPlanEntity(userId, cache());
    }

    /**
     * 解析用户当前生效套餐实体（无有效订单时返回免费套餐），同一次请求内命中缓存。
     *
     * @param userId 用户ID
     * @param cache  请求级缓存
     * @return 套餐实体
     * @throws ServiceException 套餐配置不存在
     */
    private AiPlan resolveCurrentPlanEntity(Long userId, RequestCache cache) {
        AiPlan cached = cache.currentPlanByUser.get(userId);
        if (cached != null) {
            return cached;
        }
        AiOrder activeOrder = resolveActiveOrder(userId);
        String planCode = activeOrder == null ? FREE_PLAN_CODE : activeOrder.getPlanCode();
        AiPlan plan = planByCode(planCode, cache);
        if (plan == null && !FREE_PLAN_CODE.equals(planCode)) {
            plan = planByCode(FREE_PLAN_CODE, cache);
        }
        if (plan == null) {
            throw new ServiceException("会员套餐配置不存在，请联系管理员");
        }
        cache.currentPlanByUser.put(userId, plan);
        return plan;
    }

    /**
     * 按套餐编码查询套餐，同一次请求内命中缓存。
     *
     * @param planCode 套餐编码
     * @param cache    请求级缓存
     * @return 套餐实体，不存在时为 null
     */
    private AiPlan planByCode(String planCode, RequestCache cache) {
        if (cache.planByCode.containsKey(planCode)) {
            return cache.planByCode.get(planCode);
        }
        AiPlan plan = aiPlanMapper.selectByPlanCode(planCode);
        cache.planByCode.put(planCode, plan);
        return plan;
    }

    /**
     * 查询套餐的权益列表。
     *
     * @param planId 套餐ID
     * @return 权益列表
     */
    private List<AiPlanRight> resolveRights(Long planId) {
        return resolveRights(planId, cache());
    }

    /**
     * 查询套餐的权益列表，同一次请求内命中缓存。
     *
     * @param planId 套餐ID
     * @param cache  请求级缓存
     * @return 权益列表
     */
    private List<AiPlanRight> resolveRights(Long planId, RequestCache cache) {
        List<AiPlanRight> cached = cache.rightsByPlanId.get(planId);
        if (cached != null) {
            return cached;
        }
        List<AiPlanRight> rights = aiPlanRightMapper.selectByPlanId(planId);
        List<AiPlanRight> safe = rights == null ? Collections.emptyList() : rights;
        cache.rightsByPlanId.put(planId, safe);
        return safe;
    }

    /**
     * 批量解析多个套餐的权益并写入请求级缓存。
     *
     * @param plans 套餐列表
     * @param cache 请求级缓存
     * @return planId -> 权益列表
     */
    private Map<Long, List<AiPlanRight>> resolveRightsFor(List<AiPlan> plans, RequestCache cache) {
        List<Long> missing = new ArrayList<>();
        for (AiPlan plan : plans) {
            if (plan != null && plan.getPlanId() != null && !cache.rightsByPlanId.containsKey(plan.getPlanId())) {
                missing.add(plan.getPlanId());
            }
        }
        if (!missing.isEmpty()) {
            Map<Long, List<AiPlanRight>> loaded = new HashMap<>();
            for (AiPlanRight right : aiPlanRightMapper.selectByPlanIds(missing)) {
                if (right != null && right.getPlanId() != null) {
                    loaded.computeIfAbsent(right.getPlanId(), k -> new ArrayList<>()).add(right);
                }
            }
            for (Long planId : missing) {
                cache.rightsByPlanId.put(planId, loaded.getOrDefault(planId, Collections.emptyList()));
            }
        }
        Map<Long, List<AiPlanRight>> result = new LinkedHashMap<>(plans.size());
        for (AiPlan plan : plans) {
            result.put(plan.getPlanId(), cache.rightsByPlanId.get(plan.getPlanId()));
        }
        return result;
    }

    /**
     * 判断权益列表中是否包含指定权益。
     *
     * @param rights    权益列表
     * @param rightCode 权益编码
     * @return true 为拥有该权益
     */
    private boolean hasRight(List<AiPlanRight> rights, String rightCode) {
        for (AiPlanRight right : rights) {
            if (rightCode.equalsIgnoreCase(right.getRightCode())) {
                return Boolean.parseBoolean(String.valueOf(right.getRightValue()));
            }
        }
        return false;
    }

    /**
     * 取当前请求的权益解析缓存；非 Web 上下文（单测 / 线程池）不跨调用缓存。
     *
     * @return 请求级缓存
     */
    private RequestCache cache() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return new RequestCache();
        }
        Object existing = attributes.getAttribute(REQUEST_CACHE_ATTR, RequestAttributes.SCOPE_REQUEST);
        if (existing instanceof RequestCache) {
            return (RequestCache) existing;
        }
        RequestCache fresh = new RequestCache();
        attributes.setAttribute(REQUEST_CACHE_ATTR, fresh, RequestAttributes.SCOPE_REQUEST);
        return fresh;
    }

    /**
     * 单次请求内的权益解析缓存容器。
     */
    private static final class RequestCache {
        /**
         * 套餐编码 -> 套餐
         */
        private final Map<String, AiPlan> planByCode = new HashMap<>();
        /**
         * 用户 -> 当前生效套餐（订单支付/退款时失效）
         */
        private final Map<Long, AiPlan> currentPlanByUser = new HashMap<>();
        /**
         * 套餐ID -> 权益列表
         */
        private final Map<Long, List<AiPlanRight>> rightsByPlanId = new HashMap<>();
        /**
         * 可开通套餐列表
         */
        private List<AiPlan> enabledPlans;
    }

    /**
     * 将套餐实体与权益列表转为视图对象。
     *
     * @param plan    套餐实体
     * @param rights  权益列表
     * @param current 是否为当前生效套餐
     * @return 套餐视图对象
     */
    private AiPlanVO toPlanVO(AiPlan plan, List<AiPlanRight> rights, boolean current) {
        AiPlanVO vo = new AiPlanVO();
        vo.setPlanId(plan.getPlanId());
        vo.setPlanCode(plan.getPlanCode());
        vo.setName(plan.getPlanName());
        vo.setSub(plan.getSubTitle());
        vo.setPriceAmount(plan.getPriceAmount() == null ? BigDecimal.ZERO : plan.getPriceAmount());
        vo.setPrice(formatPrice(plan.getPriceAmount()));
        vo.setUnit(resolveUnit(plan.getPriceUnit()));
        vo.setBillingCycle(plan.getPriceUnit());
        vo.setColor(plan.getThemeColor());
        vo.setPopular("1".equals(plan.getIsRecommended()));
        vo.setCurrent(current);
        vo.setCtaText(current ? "立即续费" : "立即开通");
        vo.setFeatures(buildFeatureList(rights));
        vo.setRights(buildFeatureList(rights));
        return vo;
    }

    /**
     * 构建套餐功能特性列表。
     *
     * @param rights 权益列表
     * @return 功能特性文本列表
     */
    private List<String> buildFeatureList(List<AiPlanRight> rights) {
        if (rights == null || rights.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> features = new ArrayList<>();
        for (AiPlanRight right : rights) {
            if (right == null || right.getDisplayName() == null) {
                continue;
            }
            if ("BOOLEAN".equalsIgnoreCase(right.getRightType())) {
                if (Boolean.parseBoolean(String.valueOf(right.getRightValue()))) {
                    features.add(right.getDisplayName());
                }
                continue;
            }
            features.add(String.format(Locale.ROOT, "%s %s", right.getDisplayName(), String.valueOf(right.getRightValue())));
        }
        return features;
    }

    /**
     * 从权益列表中解析整数类型的权益值。
     *
     * @param rights       权益列表
     * @param rightCode    权益编码
     * @param defaultValue 默认值
     * @return 权益整数值
     */
    private Integer parseIntegerRight(List<AiPlanRight> rights, String rightCode, Integer defaultValue) {
        for (AiPlanRight right : rights) {
            if (rightCode.equalsIgnoreCase(right.getRightCode())) {
                try {
                    return Integer.parseInt(String.valueOf(right.getRightValue()));
                } catch (NumberFormatException ex) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }

    /**
     * 额度类型映射为对应的权益编码。
     *
     * @param quotaType 额度类型
     * @return 权益编码
     */
    private String quotaRightCode(String quotaType) {
        if (AiQuotaType.LESSON.equalsIgnoreCase(quotaType)) {
            return QUOTA_LESSON;
        }
        if (AiQuotaType.ESSAY.equalsIgnoreCase(quotaType)) {
            return QUOTA_ESSAY;
        }
        return QUOTA_QUESTION;
    }

    /**
     * 获取指定额度类型的默认配额数。
     *
     * @param quotaType 额度类型
     * @return 默认配额数
     */
    private int defaultQuota(String quotaType) {
        if (AiQuotaType.LESSON.equalsIgnoreCase(quotaType)) {
            return 3;
        }
        if (AiQuotaType.ESSAY.equalsIgnoreCase(quotaType)) {
            return 3;
        }
        return 5;
    }

    /**
     * 根据计费周期解析单位中文显示。
     *
     * @param billingCycle 计费周期
     * @return 单位文本
     */
    private String resolveUnit(String billingCycle) {
        if ("YEAR".equalsIgnoreCase(billingCycle)) {
            return "/年";
        }
        if ("QUARTER".equalsIgnoreCase(billingCycle)) {
            return "/季";
        }
        return "/月";
    }

    /**
     * 格式化价格金额为 ￥ 显示。
     *
     * @param priceAmount 金额
     * @return 格式化价格文本
     */
    private String formatPrice(BigDecimal priceAmount) {
        BigDecimal safeAmount = priceAmount == null ? BigDecimal.ZERO : priceAmount;
        return "¥" + safeAmount.stripTrailingZeros().toPlainString();
    }
}
