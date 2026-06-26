package com.medical.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.appointment.entity.MedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 就诊记录 Mapper
 */
@Mapper
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

    /**
     * 根据患者ID查询就诊记录
     */
    @Select("SELECT mr.*, u.real_name as patient_name, doc_u.real_name as doctor_name, " +
            "dep.name as department_name, s.schedule_date " +
            "FROM medical_record mr " +
            "LEFT JOIN appointment a ON mr.appointment_id = a.id " +
            "LEFT JOIN user u ON a.patient_id = u.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN user doc_u ON d.user_id = doc_u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE a.patient_id = #{patientId} " +
            "ORDER BY mr.create_time DESC")
    List<MedicalRecord> selectByPatientId(@Param("patientId") Long patientId);

    /**
     * 根据医生用户ID查询就诊记录
     */
    @Select("SELECT mr.*, u.real_name as patient_name, dep.name as department_name, s.schedule_date " +
            "FROM medical_record mr " +
            "LEFT JOIN appointment a ON mr.appointment_id = a.id " +
            "LEFT JOIN user u ON a.patient_id = u.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE d.user_id = #{doctorUserId} " +
            "ORDER BY mr.create_time DESC")
    List<MedicalRecord> selectByDoctorUserId(@Param("doctorUserId") Long doctorUserId);

    /**
     * 根据预约ID查询就诊记录
     */
    @Select("SELECT mr.*, u.real_name as patient_name, dep.name as department_name, s.schedule_date " +
            "FROM medical_record mr " +
            "LEFT JOIN appointment a ON mr.appointment_id = a.id " +
            "LEFT JOIN user u ON a.patient_id = u.id " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE mr.appointment_id = #{appointmentId}")
    MedicalRecord selectByAppointmentId(@Param("appointmentId") Long appointmentId);
}
