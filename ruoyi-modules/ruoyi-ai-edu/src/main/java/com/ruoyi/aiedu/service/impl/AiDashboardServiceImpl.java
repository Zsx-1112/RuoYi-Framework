package com.ruoyi.aiedu.service.impl;

import java.util.Calendar;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.aiedu.domain.AiQuotaType;
import com.ruoyi.aiedu.domain.dto.AiMonthlyUsageDTO;
import com.ruoyi.aiedu.domain.vo.AiDashboardOverviewVO;
import com.ruoyi.aiedu.domain.vo.AiPlanVO;
import com.ruoyi.aiedu.domain.vo.AiRecentVO;
import com.ruoyi.aiedu.mapper.AiHistoryMapper;
import com.ruoyi.aiedu.mapper.AiQuestionBankMapper;
import com.ruoyi.aiedu.service.IAiDashboardService;
import com.ruoyi.aiedu.util.AiEduUtils;
import com.ruoyi.aiedu.service.IAiEntitlementService;
import com.ruoyi.aiedu.service.IAiHistoryService;

/**
 * AI首页概览业务服务实现。
 *
 * @author ruoyi
 */
@Service
public class AiDashboardServiceImpl implements IAiDashboardService {
    @Autowired
    private AiHistoryMapper aiHistoryMapper;

    @Autowired
    private AiQuestionBankMapper questionBankMapper;

    @Autowired
    private IAiHistoryService aiHistoryService;

    @Autowired
    private IAiEntitlementService aiEntitlementService;

    @Override
    public AiDashboardOverviewVO overview(Long userId) {
        Date beginTime = beginOfMonth();
        Date endTime = endOfMonth();
        AiPlanVO currentPlan = aiEntitlementService.resolveCurrentPlan(userId);

        AiDashboardOverviewVO vo = new AiDashboardOverviewVO();
        AiMonthlyUsageDTO usage = aiHistoryMapper.countMonthlyUsage(userId, beginTime, endTime);
        if (usage == null) {
            usage = new AiMonthlyUsageDTO();
        }
        vo.setQuestionUsage(usage.getQuestionCount());
        vo.setLessonUsage(usage.getLessonCount());
        vo.setEssayUsage(usage.getEssayCount());
        vo.setBankCount(questionBankMapper.countByUserId(userId));
        vo.setCurrentPlanCode(currentPlan.getPlanCode());
        vo.setCurrentPlanName(currentPlan.getName());
        vo.setRemainQuestion(aiEntitlementService.getQuotaSnapshot(userId, AiQuotaType.QUESTION).getRemainCount());
        vo.setRemainLesson(aiEntitlementService.getQuotaSnapshot(userId, AiQuotaType.LESSON).getRemainCount());
        vo.setRemainEssay(aiEntitlementService.getQuotaSnapshot(userId, AiQuotaType.ESSAY).getRemainCount());
        vo.setUpgradeHint(aiEntitlementService.buildUpgradeHints(userId).stream().findFirst().orElse(""));
        vo.setRecommendedPlanCode(aiEntitlementService.resolveRecommendedPlanCode(userId));
        vo.setPremiumFeatureHighlights(aiEntitlementService.buildRightsSummary(userId));
        vo.setRecents(aiHistoryService.queryRecentList(userId, 8).stream().map(this::toRecentVO).toList());
        return vo;
    }

    private AiRecentVO toRecentVO(com.ruoyi.aiedu.domain.vo.AiHistoryItemVO item) {
        AiRecentVO recent = new AiRecentVO();
        recent.setIcon(item.getIcon());
        recent.setColor(item.getColor());
        recent.setTitle(item.getTitle());
        recent.setCount(item.getMetricText());
        recent.setPath(item.getPath());
        recent.setCreateTime(item.getCreateTime());
        recent.setTime(item.getTimeText());
        return recent;
    }

    private Date beginOfMonth() {
        return AiEduUtils.beginOfMonth();
    }

    private Date endOfMonth() {
        return AiEduUtils.endOfMonth();
    }
}
