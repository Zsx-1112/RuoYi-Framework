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
     * 订单退款时撤销权益（重置额度为免费版额度）。
     *
     * @param userId   用户ID
     * @param operator 操作人
     */
    void onOrderRefunded(Long userId, String operator);
}
