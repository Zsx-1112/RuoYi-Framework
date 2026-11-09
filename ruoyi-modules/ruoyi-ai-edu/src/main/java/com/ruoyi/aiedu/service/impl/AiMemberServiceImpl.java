package com.ruoyi.aiedu.service.impl;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.domain.vo.AiMemberOverviewVO;
import com.ruoyi.aiedu.domain.vo.AiOrderVO;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiMemberService;

/**
 * AI会员中心业务服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiMemberServiceImpl implements IAiMemberService {
    @Autowired
    private IAiEntitlementService aiEntitlementService;

    @Autowired
    private AiQuestionBankMapper questionBankMapper;

    @Override
    public AiMemberOverviewVO overview(Long userId) {
        AiUserQuotaSnapshot questionSnapshot = aiEntitlementService.getQuotaSnapshot(userId, AiQuotaType.QUESTION);
        AiUserQuotaSnapshot lessonSnapshot = aiEntitlementService.getQuotaSnapshot(userId, AiQuotaType.LESSON);
        AiUserQuotaSnapshot essaySnapshot = aiEntitlementService.getQuotaSnapshot(userId, AiQuotaType.ESSAY);
        AiPlanVO currentPlan = aiEntitlementService.resolveCurrentPlan(userId);

        AiMemberOverviewVO vo = new AiMemberOverviewVO();
        vo.setCurrentPlan(currentPlan.getName());
        vo.setCurrentPlanCode(currentPlan.getPlanCode());
        vo.setCurrentPlanExpireTime(aiEntitlementService.resolveExpireTime(userId));
        vo.setRecommendedPlanCode(aiEntitlementService.resolveRecommendedPlanCode(userId));
        vo.setCurrentPlanSummary(aiEntitlementService.buildCurrentPlanSummary(userId));
        vo.setRightsSummary(aiEntitlementService.buildRightsSummary(userId));
        vo.setUpgradeHints(aiEntitlementService.buildUpgradeHints(userId));
        vo.setScenarioTips(aiEntitlementService.buildScenarioTips(userId));
        fillSnapshotUsage(vo, questionSnapshot, lessonSnapshot, essaySnapshot);
        vo.setBankCount(questionBankMapper.countByUserId(userId));
        vo.setPlans(aiEntitlementService.listAvailablePlans(userId));
        vo.setOrgTags(Arrays.asList("支持机构协同", "可扩展组织版能力"));
        vo.setLatestOrder(buildLatestOrder(userId));
        return vo;
    }

    private AiOrderVO buildLatestOrder(Long userId) {
        if (aiEntitlementService.resolveExpireTime(userId) == null) {
            return null;
        }
        AiPlanVO plan = aiEntitlementService.resolveCurrentPlan(userId);
        AiOrderVO order = new AiOrderVO();
        order.setPlanCode(plan.getPlanCode());
        order.setPlanName(plan.getName());
        order.setOrderStatus("PAID");
        order.setPayStatus("PAID");
        order.setEffectiveEndTime(aiEntitlementService.resolveExpireTime(userId));
        return order;
    }

    private void fillSnapshotUsage(AiMemberOverviewVO vo, AiUserQuotaSnapshot questionSnapshot,
                                   AiUserQuotaSnapshot lessonSnapshot, AiUserQuotaSnapshot essaySnapshot) {
        vo.setQuotaQuestion(valueOf(questionSnapshot.getQuotaTotal()));
        vo.setQuotaLesson(valueOf(lessonSnapshot.getQuotaTotal()));
        vo.setQuotaEssay(valueOf(essaySnapshot.getQuotaTotal()));
        vo.setUsedQuestion(valueOf(questionSnapshot.getUsedCount()));
        vo.setUsedLesson(valueOf(lessonSnapshot.getUsedCount()));
        vo.setUsedEssay(valueOf(essaySnapshot.getUsedCount()));
        vo.setRemainQuestion(valueOf(questionSnapshot.getRemainCount()));
        vo.setRemainLesson(valueOf(lessonSnapshot.getRemainCount()));
        vo.setRemainEssay(valueOf(essaySnapshot.getRemainCount()));
    }

    private Integer valueOf(Integer value) {
        return Objects.requireNonNullElse(value, 0);
    }
}
