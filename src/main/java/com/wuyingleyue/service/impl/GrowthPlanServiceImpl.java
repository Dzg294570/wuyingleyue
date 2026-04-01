package com.wuyingleyue.service.impl;

import com.wuyingleyue.entity.GrowthPlan;
import com.wuyingleyue.repository.GrowthPlanRepository;
import com.wuyingleyue.service.GrowthPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GrowthPlanServiceImpl implements GrowthPlanService {

    private final GrowthPlanRepository growthPlanRepository;

    @Override
    public List<GrowthPlan> getChildPlans(Long userId, Long childId) {
        log.info("查询成长计划 - 用户:{}, 儿童:{}", userId, childId);
        return growthPlanRepository.findByUserIdAndChildIdOrderByTargetDateDesc(userId, childId);
    }

    @Override
    public GrowthPlan getPlanById(Long id) {
        log.info("查询成长计划详情 - ID:{}", id);
        return growthPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("计划不存在"));
    }

    @Override
    @Transactional
    public GrowthPlan createPlan(GrowthPlan plan) {
        log.info("创建成长计划 - 标题:{}, 目标日期:{}", plan.getTitle(), plan.getTargetDate());
        return growthPlanRepository.save(plan);
    }

    @Override
    @Transactional
    public GrowthPlan updatePlan(Long id, GrowthPlan plan) {
        log.info("更新成长计划 - ID:{}, 标题:{}", id, plan.getTitle());
        GrowthPlan existing = getPlanById(id);
        existing.setTitle(plan.getTitle());
        existing.setTargetDate(plan.getTargetDate());
        existing.setDescription(plan.getDescription());
        existing.setStatus(plan.getStatus());
        return growthPlanRepository.save(existing);
    }

    @Override
    @Transactional
    public void deletePlan(Long id) {
        log.info("删除成长计划 - ID:{}", id);
        growthPlanRepository.deleteById(id);
    }

    @Override
    @Transactional
    public GrowthPlan completePlan(Long id) {
        log.info("完成成长计划 - ID:{}", id);
        GrowthPlan plan = getPlanById(id);
        plan.setStatus("COMPLETED");
        plan.setCompletedDate(LocalDate.now());
        return growthPlanRepository.save(plan);
    }
}
