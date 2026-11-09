package com.ruoyi.aiedu.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.AiPlanRight;
import com.ruoyi.aiedu.mapper.AiPlanMapper;
import com.ruoyi.aiedu.mapper.AiPlanRightMapper;
import com.ruoyi.aiedu.service.IAiAdminPlanService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;

@Service
public class AiAdminPlanServiceImpl implements IAiAdminPlanService {

    @Autowired
    private AiPlanMapper aiPlanMapper;

    @Autowired
    private AiPlanRightMapper aiPlanRightMapper;

    @Override
    public List<AiPlan> selectAllPlans(AiPlan plan) {
        return aiPlanMapper.selectAllPlans(plan);
    }

    @Override
    public AiPlan selectPlanById(Long planId) {
        return aiPlanMapper.selectPlanById(planId);
    }

    @Override
    public List<AiPlanRight> selectRightsByPlanId(Long planId) {
        return aiPlanRightMapper.selectByPlanId(planId);
    }

    @Override
    public int insertPlan(AiPlan plan) {
        plan.setCreateTime(DateUtils.getNowDate());
        plan.setUpdateTime(DateUtils.getNowDate());
        return aiPlanMapper.insertPlan(plan);
    }

    @Override
    public int updatePlan(AiPlan plan) {
        plan.setUpdateTime(DateUtils.getNowDate());
        return aiPlanMapper.updatePlan(plan);
    }

    @Override
    public int updatePlanStatus(Long planId, String status, String username) {
        AiPlan plan = new AiPlan();
        plan.setPlanId(planId);
        plan.setStatus(status);
        plan.setUpdateBy(username);
        plan.setUpdateTime(DateUtils.getNowDate());
        return aiPlanMapper.updatePlanStatus(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlanWithRights(AiPlan plan, List<AiPlanRight> rights) {
        Date now = DateUtils.getNowDate();
        // 判断是否为新增计划
        if (plan.getPlanId() == null) {
            // 新增计划时设置创建时间和更新时间
            plan.setCreateTime(now);
            plan.setUpdateTime(now);
            // 插入新计划
            aiPlanMapper.insertPlan(plan);
        } else {
            // 更新计划时只设置更新时间
            plan.setUpdateTime(now);
            // 更新计划信息
            aiPlanMapper.updatePlan(plan);
            // 删除原有权限配置，为重新插入做准备
            aiPlanRightMapper.deleteByPlanId(plan.getPlanId());
        }
        // 如果权限列表不为空，一次多值 INSERT 写入，避免逐条插入
        if (rights != null && !rights.isEmpty()) {
            for (AiPlanRight right : rights) {
                // 设置权限记录关联的计划ID
                right.setPlanId(plan.getPlanId());
            }
            aiPlanRightMapper.insertPlanRightBatch(rights);
        }
    }

}
