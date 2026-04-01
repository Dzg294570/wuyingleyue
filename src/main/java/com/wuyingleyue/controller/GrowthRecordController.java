package com.wuyingleyue.controller;

import com.wuyingleyue.entity.GrowthRecord;
import com.wuyingleyue.service.GrowthRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/growth-records")
@RequiredArgsConstructor
@CrossOrigin("*")
public class GrowthRecordController {

    private final GrowthRecordService growthRecordService;

    @GetMapping
    public ResponseEntity<List<GrowthRecord>> getRecords(
            @RequestParam Long userId,
            @RequestParam Long childId,
            @RequestParam String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        log.info("查询成长记录 - userId:{}, childId:{}, type:{}", userId, childId, type);

        List<GrowthRecord> records;
        if (startDate != null && endDate != null) {
            records = growthRecordService.getRecordsBetween(userId, childId, type, startDate, endDate);
        } else {
            records = growthRecordService.getChildRecords(userId, childId, type);
        }

        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrowthRecord> getRecord(@PathVariable Long id) {
        log.info("查询成长记录详情 - id:{}", id);
        return ResponseEntity.ok(growthRecordService.getRecordById(id));
    }

    @PostMapping
    public ResponseEntity<GrowthRecord> createRecord(@RequestBody GrowthRecord record) {
        log.info("创建成长记录 - type:{}, date:{}, value:{}",
                record.getRecordType(), record.getRecordDate(), record.getValue());
        GrowthRecord saved = growthRecordService.createRecord(record);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GrowthRecord> updateRecord(@PathVariable Long id, @RequestBody GrowthRecord record) {
        log.info("更新成长记录 - id:{}, value:{}", id, record.getValue());
        GrowthRecord updated = growthRecordService.updateRecord(id, record);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        log.info("删除成长记录 - id:{}", id);
        growthRecordService.deleteRecord(id);
        return ResponseEntity.ok().build();
    }
}
