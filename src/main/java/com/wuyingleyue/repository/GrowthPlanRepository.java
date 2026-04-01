package com.wuyingleyue.repository;

import com.wuyingleyue.entity.GrowthPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrowthPlanRepository extends JpaRepository<GrowthPlan, Long> {

    List<GrowthPlan> findByUserIdAndChildIdOrderByTargetDateDesc(Long userId, Long childId);

    List<GrowthPlan> findByUserIdAndChildIdAndStatusOrderByTargetDateDesc(
            Long userId, Long childId, String status);

    int deleteByUserIdAndChildId(Long userId, Long childId);
}
