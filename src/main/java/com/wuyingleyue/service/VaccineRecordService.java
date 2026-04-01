package com.wuyingleyue.service;

import com.wuyingleyue.entity.VaccineRecord;
import java.util.List;

public interface VaccineRecordService {

    List<VaccineRecord> getChildVaccines(Long userId, Long childId);

    VaccineRecord getVaccineById(Long id);

    VaccineRecord createVaccine(VaccineRecord record);

    VaccineRecord updateVaccine(Long id, VaccineRecord record);

    void deleteVaccine(Long id);
}
