package com.ruoyi.aiedu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.aiedu.domain.AiPlan;

/**
 * AI 商业套餐 Mapper。
 *
 * @author ruoyi
 */
public interface AiPlanMapper {
    AiPlan selectByPlanCode(@Param("planCode") String planCode);

    List<AiPlan> selectEnabledPlans();

    AiPlan selectPlanById(@Param("planId") Long planId);

    List<AiPlan> selectAllPlans(AiPlan plan);

    int insertPlan(AiPlan plan);

    int updatePlan(AiPlan plan);

    int updatePlanStatus(AiPlan plan);
}
