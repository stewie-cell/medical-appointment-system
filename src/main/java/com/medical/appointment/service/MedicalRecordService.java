package com.medical.appointment.service;

import com.medical.appointment.dto.MedicalRecordRequest;
import com.medical.appointment.entity.MedicalRecord;

import java.util.List;

/**
 * 就诊记录服务接口
 */
public interface MedicalRecordService {

    /**
     * 创建就诊记录（医生填写）
     */
    MedicalRecord createMedicalRecord(MedicalRecordRequest request, Long doctorUserId);

    /**
     * 患者查询自己的就诊记录
     */
    List<MedicalRecord> getRecordsByPatientId(Long patientId);

    /**
     * 医生查询自己的就诊记录
     */
    List<MedicalRecord> getRecordsByDoctorUserId(Long doctorUserId);
}
