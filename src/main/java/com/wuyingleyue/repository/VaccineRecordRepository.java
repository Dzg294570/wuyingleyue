package com.wuyingleyue.repository;

import com.wuyingleyue.entity.VaccineRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VaccineRecordRepository extends JpaRepository<VaccineRecord, Long> {

    List<VaccineRecord> findByUserIdAndChildIdOrderByVaccinationDateDesc(Long userId, Long childId);

    int deleteByUserIdAndChildId(Long userId, Long childId);
}
