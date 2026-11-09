package com.ruoyi.aiedu.domain.dto;

import java.util.List;

import com.ruoyi.aiedu.domain.AiPlan;
import com.ruoyi.aiedu.domain.AiPlanRight;

public class AiPlanSaveDTO {
    private AiPlan plan;
    private List<AiPlanRight> rights;

    public AiPlan getPlan() {
        return plan;
    }

    public void setPlan(AiPlan plan) {
        this.plan = plan;
    }

    public List<AiPlanRight> getRights() {
        return rights;
    }

    public void setRights(List<AiPlanRight> rights) {
        this.rights = rights;
    }
}
