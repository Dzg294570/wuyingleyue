package com.wuyingleyue.service.impl;

import com.wuyingleyue.entity.GrowthRecord;
import com.wuyingleyue.repository.GrowthRecordRepository;
import com.wuyingleyue.service.GrowthRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GrowthRecordServiceImpl implements GrowthRecordService {

    private final GrowthRecordRepository growthRecordRepository;

    @Override
    public List<GrowthRecord> getChildRecords(Long userId, Long childId, String recordType) {
        log.info("查询成长记录 - 用户:{}, 儿童:{}, 类型:{}", userId, childId, recordType);
        return growthRecordRepository.findByUserIdAndChildIdAndRecordTypeOrderByRecordDateDesc(
                userId, childId, recordType);
    }

    @Override
    public List<GrowthRecord> getRecordsBetween(Long userId, Long childId, String recordType,
                                                LocalDate startDate, LocalDate endDate) {
        log.info("查询日期范围内的成长记录 - 用户:{}, 儿童:{}, 类型:{}，开始:{}, 结束:{}",
                userId, childId, recordType, startDate, endDate);
        return growthRecordRepository.findByUserIdAndChildIdAndRecordTypeAndRecordDateBetweenOrderByRecordDateDesc(
                userId, childId, recordType, startDate, endDate);
    }

    @Override
    public GrowthRecord getRecordById(Long id) {
        log.info("查询成长记录详情 - ID:{}", id);
        return growthRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
    }

    @Override
    @Transactional
    public GrowthRecord createRecord(GrowthRecord record) {
        log.info("创建成长记录 - 类型:{}, 日期:{}, 数值:{}",
                record.getRecordType(), record.getRecordDate(), record.getValue());
        return growthRecordRepository.save(record);
    }

    @Override
    @Transactional
    public GrowthRecord updateRecord(Long id, GrowthRecord record) {
        log.info("更新成长记录 - ID:{}, 类型:{}, 数值:{}", id, record.getRecordType(), record.getValue());
        GrowthRecord existing = getRecordById(id);
        existing.setRecordDate(record.getRecordDate());
        existing.setValue(record.getValue());
        existing.setNote(record.getNote());
        return growthRecordRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteRecord(Long id) {
        log.info("删除成长记录 - ID:{}", id);
        growthRecordRepository.deleteById(id);
    }
}
