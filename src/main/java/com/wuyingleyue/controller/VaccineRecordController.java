package com.wuyingleyue.controller;

import com.wuyingleyue.entity.VaccineRecord;
import com.wuyingleyue.service.VaccineRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/vaccine-records")
@RequiredArgsConstructor
@CrossOrigin("*")
public class VaccineRecordController {

    private final VaccineRecordService vaccineRecordService;

    @GetMapping
    public ResponseEntity<List<VaccineRecord>> getRecords(
            @RequestParam Long userId,
            @RequestParam Long childId) {

        log.info("查询疫苗记录 - userId:{}, childId:{}", userId, childId);
        List<VaccineRecord> records = vaccineRecordService.getChildVaccines(userId, childId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VaccineRecord> getRecord(@PathVariable Long id) {
        log.info("查询疫苗记录详情 - id:{}", id);
        return ResponseEntity.ok(vaccineRecordService.getVaccineById(id));
    }

    @PostMapping
    public ResponseEntity<VaccineRecord> createRecord(@RequestBody VaccineRecord record) {
        log.info("创建疫苗记录 - name:{}, date:{}", record.getVaccineName(), record.getVaccinationDate());
        VaccineRecord saved = vaccineRecordService.createVaccine(record);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VaccineRecord> updateRecord(@PathVariable Long id, @RequestBody VaccineRecord record) {
        log.info("更新疫苗记录 - id:{}, name:{}", id, record.getVaccineName());
        VaccineRecord updated = vaccineRecordService.updateVaccine(id, record);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        log.info("删除疫苗记录 - id:{}", id);
        vaccineRecordService.deleteVaccine(id);
        return ResponseEntity.ok().build();
    }
}
