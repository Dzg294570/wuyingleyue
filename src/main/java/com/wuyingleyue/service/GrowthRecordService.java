package com.wuyingleyue.service;

import com.wuyingleyue.entity.GrowthRecord;
import java.time.LocalDate;
import java.util.List;

public interface GrowthRecordService {

    List<GrowthRecord> getChildRecords(Long userId, Long childId, String recordType);

    List<GrowthRecord> getRecordsBetween(Long userId, Long childId, String recordType,
                                         LocalDate startDate, LocalDate endDate);

    GrowthRecord getRecordById(Long id);

    GrowthRecord createRecord(GrowthRecord record);

    GrowthRecord updateRecord(Long id, GrowthRecord record);

    void deleteRecord(Long id);
}
