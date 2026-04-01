package com.wuyingleyue.service;

import com.wuyingleyue.entity.GrowthPlan;
import java.util.List;

public interface GrowthPlanService {

    List<GrowthPlan> getChildPlans(Long userId, Long childId);

    GrowthPlan getPlanById(Long id);

    GrowthPlan createPlan(GrowthPlan plan);

    GrowthPlan updatePlan(Long id, GrowthPlan plan);

    void deletePlan(Long id);

    GrowthPlan completePlan(Long id);
}
