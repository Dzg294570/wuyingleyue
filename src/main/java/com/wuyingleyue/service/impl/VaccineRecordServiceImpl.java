package com.wuyingleyue.service.impl;

import com.wuyingleyue.entity.VaccineRecord;
import com.wuyingleyue.repository.VaccineRecordRepository;
import com.wuyingleyue.service.VaccineRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VaccineRecordServiceImpl implements VaccineRecordService {

    private final VaccineRecordRepository vaccineRecordRepository;

    @Override
    public List<VaccineRecord> getChildVaccines(Long userId, Long childId) {
        log.info("查询疫苗记录 - 用户:{}, 儿童:{}", userId, childId);
        return vaccineRecordRepository.findByUserIdAndChildIdOrderByVaccinationDateDesc(userId, childId);
    }

    @Override
    public VaccineRecord getVaccineById(Long id) {
        log.info("查询疫苗记录详情 - ID:{}", id);
        return vaccineRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("疫苗记录不存在"));
    }

    @Override
    @Transactional
    public VaccineRecord createVaccine(VaccineRecord record) {
        log.info("创建疫苗记录 - 名称:{}, 日期:{}", record.getVaccineName(), record.getVaccinationDate());
        return vaccineRecordRepository.save(record);
    }

    @Override
    @Transactional
    public VaccineRecord updateVaccine(Long id, VaccineRecord record) {
        log.info("更新疫苗记录 - ID:{}, 名称:{}", id, record.getVaccineName());
        VaccineRecord existing = getVaccineById(id);
        existing.setVaccineName(record.getVaccineName());
        existing.setVaccinationDate(record.getVaccinationDate());
        existing.setLocation(record.getLocation());
        existing.setRemark(record.getRemark());
        return vaccineRecordRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteVaccine(Long id) {
        log.info("删除疫苗记录 - ID:{}", id);
        vaccineRecordRepository.deleteById(id);
    }
}
