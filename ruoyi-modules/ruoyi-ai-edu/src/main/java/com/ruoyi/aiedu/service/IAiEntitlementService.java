package com.ruoyi.aiedu.service;

import java.util.Date;
import java.util.List;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;

/**
 * AI 商业权益服务。
 *
 * @author ruoyi
 */
public interface IAiEntitlementService {
    AiPlanVO resolveCurrentPlan(Long userId);

    List<AiPlanVO> listAvailablePlans(Long userId);

    Date resolveExpireTime(Long userId);

    List<String> buildRightsSummary(Long userId);

    List<String> buildUpgradeHints(Long userId);

    List<String> buildScenarioTips(Long userId);

    String resolveRecommendedPlanCode(Long userId);

    String buildCurrentPlanSummary(Long userId);

    AiUserQuotaSnapshot getQuotaSnapshot(Long userId, String quotaType);

    Integer resolveQuotaTotal(Long userId, String quotaType);

    boolean hasRight(Long userId, String rightCode);

    void checkExportRight(Long userId, String rightCode);

    void onOrderPaid(Long userId, String operator);

    /**
     * 订单退款/关闭后重算权益。
     *
     * <p>按「仍生效的订单」重新解析当前套餐；没有生效订单时回到免费版额度。
     * 不能无条件重置为免费版，否则用户同时持有的其他有效订单会被误伤。</p>
     *
     * @param userId   用户ID
     * @param operator 操作人
     */
    void onOrderRefunded(Long userId, String operator);

    /**
     * 计算购买指定套餐的生效开始时间。
     *
     * <p>同套餐续费从当前到期时间接续（剩余天数不丢失），
     * 首次开通或切换套餐从当前时间开始。</p>
     *
     * @param userId   用户ID
     * @param planCode 套餐编码
     * @return 生效开始时间
     */
    Date resolveEffectiveStartTime(Long userId, String planCode);

    /**
     * 解析套餐的计费周期月数（MONTH=1、QUARTER=3、YEAR=12）。
     *
     * @param planCode 套餐编码
     * @return 月数，套餐不存在时按 1 个月处理
     */
    int resolvePlanDurationMonths(String planCode);
}
