package com.ruoyi.aiedu.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

import com.ruoyi.aiedu.domain.AiOrder;
import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.AiPlanRight;
import com.ruoyi.aiedu.domain.AiUserQuotaSnapshot;
import com.ruoyi.aiedu.mapper.AiOrderMapper;
import com.ruoyi.aiedu.mapper.AiPlanMapper;
import com.ruoyi.aiedu.mapper.AiPlanRightMapper;
import com.ruoyi.aiedu.service.IAiQuotaService;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.common.core.exception.ServiceException;

/**
 * AiEntitlementServiceImpl 权益判断测试。
 */
@ExtendWith(MockitoExtension.class)
class AiEntitlementServiceImplTest {

    @Mock
    private AiPlanMapper aiPlanMapper;

    @Mock
    private AiPlanRightMapper aiPlanRightMapper;

    @Mock
    private AiOrderMapper aiOrderMapper;

    @Mock
    private IAiQuotaService aiQuotaService;

    @InjectMocks
    private AiEntitlementServiceImpl service;

    @Test
    void testResolveCurrentPlanFallsBackToFreePlanWhenUserHasNoPaidOrder() {
        Long userId = 1L;
        AiPlan freePlan = buildPlan(1L, "FREE", "免费版", Integer.valueOf(1), Boolean.FALSE);

        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class))).thenReturn(null);
        when(aiPlanMapper.selectByPlanCode("FREE")).thenReturn(freePlan);
        when(aiPlanRightMapper.selectByPlanId(1L)).thenReturn(Arrays.asList(
                buildRight(1L, 1L, "QUESTION_MONTHLY_QUOTA", "5", "NUMBER", "AI出题次数"),
                buildRight(2L, 1L, "EXPORT_ESSAY", "false", "BOOLEAN", "作文导出")
        ));

        AiPlanVO plan = service.resolveCurrentPlan(userId);

        assertThat(plan.getPlanCode()).isEqualTo("FREE");
        assertThat(plan.getName()).isEqualTo("免费版");
        assertThat(plan.getCurrent()).isTrue();
        assertThat(plan.getRights()).hasSize(1);
        assertThat(plan.getRights()).contains("AI出题次数 5");
    }

    @Test
    void testCheckExportRightThrowsUpgradeExceptionWhenCurrentPlanHasNoEssayExport() {
        Long userId = 1L;
        AiPlan freePlan = buildPlan(1L, "FREE", "免费版", Integer.valueOf(1), Boolean.FALSE);

        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class))).thenReturn(null);
        when(aiPlanMapper.selectByPlanCode("FREE")).thenReturn(freePlan);
        when(aiPlanRightMapper.selectByPlanId(1L)).thenReturn(Arrays.asList(
                buildRight(1L, 1L, "QUESTION_MONTHLY_QUOTA", "5", "NUMBER", "AI出题次数"),
                buildRight(2L, 1L, "EXPORT_ESSAY", "false", "BOOLEAN", "作文导出")
        ));

        assertThatThrownBy(() -> service.checkExportRight(userId, "EXPORT_ESSAY"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("当前套餐暂不支持该导出能力");
    }

    @Test
    void testBuildRightsSummaryIncludesRemainQuotaAndExportFlags() {
        Long userId = 1L;
        AiPlan proPlan = buildPlan(2L, "PRO", "专业会员", Integer.valueOf(2), Boolean.TRUE);
        AiUserQuotaSnapshot questionSnapshot = buildSnapshot(100, 40, 60);
        AiUserQuotaSnapshot lessonSnapshot = buildSnapshot(60, 20, 40);
        AiUserQuotaSnapshot essaySnapshot = buildSnapshot(80, 10, 70);

        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class))).thenReturn(buildOrder("PRO", new Date()));
        when(aiPlanMapper.selectByPlanCode("PRO")).thenReturn(proPlan);
        when(aiPlanRightMapper.selectByPlanId(2L)).thenReturn(Arrays.asList(
                buildRight(1L, 2L, "QUESTION_MONTHLY_QUOTA", "100", "NUMBER", "AI出题次数"),
                buildRight(2L, 2L, "LESSON_MONTHLY_QUOTA", "60", "NUMBER", "AI备课次数"),
                buildRight(3L, 2L, "ESSAY_MONTHLY_QUOTA", "80", "NUMBER", "作文批改次数"),
                buildRight(4L, 2L, "EXPORT_QUESTION", "true", "BOOLEAN", "题目导出"),
                buildRight(5L, 2L, "EXPORT_ESSAY", "true", "BOOLEAN", "作文导出")
        ));
        when(aiQuotaService.getQuotaSnapshot(userId, "question")).thenReturn(questionSnapshot);
        when(aiQuotaService.getQuotaSnapshot(userId, "lesson")).thenReturn(lessonSnapshot);
        when(aiQuotaService.getQuotaSnapshot(userId, "essay")).thenReturn(essaySnapshot);

        List<String> summary = service.buildRightsSummary(userId);

        assertThat(summary).contains("AI出题剩余 60 次", "AI备课剩余 40 次", "作文批改剩余 70 次", "支持题目导出", "支持作文导出");
    }

    @Test
    void testResolveEffectiveStartTimeStacksSamePlanRenewal() {
        Long userId = 1L;
        Date currentExpiry = com.ruoyi.common.core.utils.DateUtils.addMonths(new Date(), 5);
        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class)))
                .thenReturn(buildOrder("PRO", currentExpiry));

        Date start = service.resolveEffectiveStartTime(userId, "pro");

        // 提前续费同套餐：从原到期时间接续，不丢剩余天数
        assertThat(start).isEqualTo(currentExpiry);
    }

    @Test
    void testResolveEffectiveStartTimeRestartsForDifferentPlan() {
        Long userId = 1L;
        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class)))
                .thenReturn(buildOrder("PRO", com.ruoyi.common.core.utils.DateUtils.addMonths(new Date(), 5)));

        Date start = service.resolveEffectiveStartTime(userId, "PRO_PLUS");

        assertThat(start).isCloseTo(new Date(), 5000);
    }

    @Test
    void testOnOrderRefundedRecomputesQuotaFromRemainingActiveOrder() {
        Long userId = 1L;
        AiPlan proPlan = buildPlan(2L, "PRO", "专业会员", Integer.valueOf(2), Boolean.TRUE);
        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class)))
                .thenReturn(buildOrder("PRO", com.ruoyi.common.core.utils.DateUtils.addMonths(new Date(), 1)));
        when(aiPlanMapper.selectByPlanCode("PRO")).thenReturn(proPlan);
        when(aiPlanRightMapper.selectByPlanId(2L)).thenReturn(Arrays.asList(
                buildRight(1L, 2L, "QUESTION_MONTHLY_QUOTA", "100", "NUMBER", "AI出题次数"),
                buildRight(2L, 2L, "LESSON_MONTHLY_QUOTA", "60", "NUMBER", "AI备课次数"),
                buildRight(3L, 2L, "ESSAY_MONTHLY_QUOTA", "80", "NUMBER", "作文批改次数")
        ));

        service.onOrderRefunded(userId, "admin");

        // 还有生效订单时按该套餐重算，不能无条件打回免费版
        org.mockito.Mockito.verify(aiQuotaService).syncQuotaSnapshot(userId, "question", 100, "admin");
        org.mockito.Mockito.verify(aiQuotaService).syncQuotaSnapshot(userId, "lesson", 60, "admin");
        org.mockito.Mockito.verify(aiQuotaService).syncQuotaSnapshot(userId, "essay", 80, "admin");
    }

    @Test
    void testOnOrderRefundedFallsBackToFreeQuotaWhenNoActiveOrderLeft() {
        Long userId = 1L;
        AiPlan freePlan = buildPlan(1L, "FREE", "免费版", Integer.valueOf(1), Boolean.FALSE);
        when(aiOrderMapper.selectLatestActivePaidOrderByUserId(eq(userId), org.mockito.ArgumentMatchers.any(Date.class)))
                .thenReturn(null);
        when(aiPlanMapper.selectByPlanCode("FREE")).thenReturn(freePlan);
        when(aiPlanRightMapper.selectByPlanId(1L)).thenReturn(Collections.emptyList());

        service.onOrderRefunded(userId, "admin");

        org.mockito.Mockito.verify(aiQuotaService).syncQuotaSnapshot(userId, "question", 5, "admin");
        org.mockito.Mockito.verify(aiQuotaService).syncQuotaSnapshot(userId, "lesson", 3, "admin");
        org.mockito.Mockito.verify(aiQuotaService).syncQuotaSnapshot(userId, "essay", 3, "admin");
    }

    private AiPlan buildPlan(Long planId, String planCode, String planName, Integer displayOrder, Boolean recommended) {
        AiPlan plan = new AiPlan();
        plan.setPlanId(planId);
        plan.setPlanCode(planCode);
        plan.setPlanName(planName);
        plan.setDisplayOrder(displayOrder);
        plan.setIsRecommended(recommended ? "1" : "0");
        plan.setPriceAmount(new BigDecimal("29.00"));
        plan.setPriceUnit("MONTH");
        plan.setThemeColor("#2563eb");
        plan.setSubTitle("适合课堂高频教学");
        plan.setStatus("0");
        return plan;
    }

    private AiPlanRight buildRight(Long rightId, Long planId, String code, String value, String type, String displayName) {
        AiPlanRight right = new AiPlanRight();
        right.setRightId(rightId);
        right.setPlanId(planId);
        right.setRightCode(code);
        right.setRightValue(value);
        right.setRightType(type);
        right.setDisplayName(displayName);
        right.setDisplayGroup("core");
        right.setDisplayOrder(1);
        return right;
    }

    private AiOrder buildOrder(String planCode, Date expireTime) {
        AiOrder order = new AiOrder();
        order.setPlanCode(planCode);
        order.setEffectiveEndTime(expireTime);
        order.setOrderStatus("PAID");
        return order;
    }

    private AiUserQuotaSnapshot buildSnapshot(int total, int used, int remain) {
        AiUserQuotaSnapshot snapshot = new AiUserQuotaSnapshot();
        snapshot.setQuotaTotal(total);
        snapshot.setUsedCount(used);
        snapshot.setRemainCount(remain);
        return snapshot;
    }
}
