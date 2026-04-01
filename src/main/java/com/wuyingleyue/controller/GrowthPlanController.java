package com.wuyingleyue.controller;

import com.wuyingleyue.entity.GrowthPlan;
import com.wuyingleyue.service.GrowthPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/growth-plans")
@RequiredArgsConstructor
@CrossOrigin("*")
public class GrowthPlanController {

    private final GrowthPlanService growthPlanService;

    @GetMapping
    public ResponseEntity<List<GrowthPlan>> getPlans(
            @RequestParam Long userId,
            @RequestParam Long childId) {

        log.info("查询成长计划 - userId:{}, childId:{}", userId, childId);
        List<GrowthPlan> plans = growthPlanService.getChildPlans(userId, childId);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrowthPlan> getPlan(@PathVariable Long id) {
        log.info("查询成长计划详情 - id:{}", id);
        return ResponseEntity.ok(growthPlanService.getPlanById(id));
    }

    @PostMapping
    public ResponseEntity<GrowthPlan> createPlan(@RequestBody GrowthPlan plan) {
        log.info("创建成长计划 - title:{}, targetDate:{}", plan.getTitle(), plan.getTargetDate());
        GrowthPlan saved = growthPlanService.createPlan(plan);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GrowthPlan> updatePlan(@PathVariable Long id, @RequestBody GrowthPlan plan) {
        log.info("更新成长计划 - id:{}, title:{}", id, plan.getTitle());
        GrowthPlan updated = growthPlanService.updatePlan(id, plan);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<GrowthPlan> completePlan(@PathVariable Long id) {
        log.info("完成成长计划 - id:{}", id);
        GrowthPlan completed = growthPlanService.completePlan(id);
        return ResponseEntity.ok(completed);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        log.info("删除成长计划 - id:{}", id);
        growthPlanService.deletePlan(id);
        return ResponseEntity.ok().build();
    }
}
