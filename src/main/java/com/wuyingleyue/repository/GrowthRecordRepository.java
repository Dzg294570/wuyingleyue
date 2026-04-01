package com.wuyingleyue.repository;

import com.wuyingleyue.entity.GrowthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GrowthRecordRepository extends JpaRepository<GrowthRecord, Long> {

    List<GrowthRecord> findByUserIdAndChildIdAndRecordTypeOrderByRecordDateDesc(
            Long userId, Long childId, String recordType);

    List<GrowthRecord> findByUserIdAndChildIdAndRecordTypeAndRecordDateBetweenOrderByRecordDateDesc(
            Long userId, Long childId, String recordType, LocalDate startDate, LocalDate endDate);

    int deleteByUserIdAndChildId(Long userId, Long childId);
}
