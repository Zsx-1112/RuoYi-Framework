package com.ruoyi.aiedu.service;

import java.util.List;

import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.AiPlanRight;

public interface IAiAdminPlanService {
    List<AiPlan> selectAllPlans(AiPlan plan);

    AiPlan selectPlanById(Long planId);

    List<AiPlanRight> selectRightsByPlanId(Long planId);

    int insertPlan(AiPlan plan);

    int updatePlan(AiPlan plan);

    int updatePlanStatus(Long planId, String status, String username);

    void savePlanWithRights(AiPlan plan, List<AiPlanRight> rights);
}
