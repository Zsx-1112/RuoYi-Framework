package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.domain.vo.AiMemberOverviewVO;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.service.IAiEntitlementService;

/**
 * AiMemberServiceImpl 商业化会员视图测试。
 */
@ExtendWith(MockitoExtension.class)
class AiMemberServiceImplTest {

    @Mock
    private IAiEntitlementService aiEntitlementService;

    @Mock
    private AiQuestionBankMapper questionBankMapper;

    @InjectMocks
    private AiMemberServiceImpl service;

    @Test
    void testOverviewBuildsCommercialMemberDataFromEntitlementSnapshot() {
        Long userId = 1L;
        AiUserQuotaSnapshot questionSnapshot = buildSnapshot(100, 40, 60);
        AiUserQuotaSnapshot lessonSnapshot = buildSnapshot(50, 10, 40);
        AiUserQuotaSnapshot essaySnapshot = buildSnapshot(80, 20, 60);

        AiPlanVO currentPlan = buildPlan("PRO", "专业会员", Boolean.TRUE, "立即续费");
        AiPlanVO recommendedPlan = buildPlan("ADVANCED", "高级会员", Boolean.TRUE, "升级到高级版");
        List<AiPlanVO> plans = Arrays.asList(currentPlan, recommendedPlan);
        Date expireTime = new Date();

        when(aiEntitlementService.getQuotaSnapshot(userId, "question")).thenReturn(questionSnapshot);
        when(aiEntitlementService.getQuotaSnapshot(userId, "lesson")).thenReturn(lessonSnapshot);
        when(aiEntitlementService.getQuotaSnapshot(userId, "essay")).thenReturn(essaySnapshot);
        when(aiEntitlementService.listAvailablePlans(userId)).thenReturn(plans);
        when(aiEntitlementService.resolveCurrentPlan(userId)).thenReturn(currentPlan);
        when(aiEntitlementService.resolveExpireTime(userId)).thenReturn(expireTime);
        when(aiEntitlementService.buildRightsSummary(userId)).thenReturn(Arrays.asList("支持教师版导出", "支持家长版导出"));
        when(aiEntitlementService.buildUpgradeHints(userId)).thenReturn(Collections.singletonList("升级后可解锁更高额度与专业导出"));
        when(aiEntitlementService.buildScenarioTips(userId)).thenReturn(Collections.singletonList("当前套餐支持 40 次 AI 备课"));
        when(aiEntitlementService.resolveRecommendedPlanCode(userId)).thenReturn("ADVANCED");
        when(aiEntitlementService.buildCurrentPlanSummary(userId)).thenReturn("专业会员支持高频教学与导出能力");
        when(questionBankMapper.countByUserId(userId)).thenReturn(128);

        AiMemberOverviewVO overview = service.overview(userId);

        assertThat(overview.getCurrentPlan()).isEqualTo("专业会员");
        assertThat(overview.getCurrentPlanCode()).isEqualTo("PRO");
        assertThat(overview.getCurrentPlanExpireTime()).isEqualTo(expireTime);
        assertThat(overview.getRecommendedPlanCode()).isEqualTo("ADVANCED");
        assertThat(overview.getCurrentPlanSummary()).isEqualTo("专业会员支持高频教学与导出能力");
        assertThat(overview.getRightsSummary()).containsExactly("支持教师版导出", "支持家长版导出");
        assertThat(overview.getUpgradeHints()).containsExactly("升级后可解锁更高额度与专业导出");
        assertThat(overview.getScenarioTips()).containsExactly("当前套餐支持 40 次 AI 备课");
        assertThat(overview.getQuotaQuestion()).isEqualTo(100);
        assertThat(overview.getUsedQuestion()).isEqualTo(40);
        assertThat(overview.getRemainQuestion()).isEqualTo(60);
        assertThat(overview.getQuotaLesson()).isEqualTo(50);
        assertThat(overview.getUsedLesson()).isEqualTo(10);
        assertThat(overview.getRemainLesson()).isEqualTo(40);
        assertThat(overview.getQuotaEssay()).isEqualTo(80);
        assertThat(overview.getUsedEssay()).isEqualTo(20);
        assertThat(overview.getRemainEssay()).isEqualTo(60);
        assertThat(overview.getBankCount()).isEqualTo(128);
        assertThat(overview.getPlans()).hasSize(2);
    }

    private AiUserQuotaSnapshot buildSnapshot(int total, int used, int remain) {
        AiUserQuotaSnapshot snapshot = new AiUserQuotaSnapshot();
        snapshot.setQuotaTotal(total);
        snapshot.setUsedCount(used);
        snapshot.setRemainCount(remain);
        return snapshot;
    }

    private AiPlanVO buildPlan(String planCode, String name, Boolean current, String ctaText) {
        AiPlanVO plan = new AiPlanVO();
        plan.setPlanCode(planCode);
        plan.setName(name);
        plan.setCurrent(current);
        plan.setCtaText(ctaText);
        plan.setPriceAmount(new BigDecimal("69.00"));
        plan.setBillingCycle("MONTH");
        return plan;
    }
}
