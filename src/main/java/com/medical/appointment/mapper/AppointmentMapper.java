package com.medical.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.appointment.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 预约 Mapper
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /**
     * 查询患者的预约列表（包含关联信息）
     */
    @Select("SELECT a.*, u.real_name as doctor_name, dep.name as department_name, " +
            "s.schedule_date, s.start_time, s.end_time " +
            "FROM appointment a " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE a.patient_id = #{patientId} " +
            "ORDER BY a.create_time DESC")
    List<Appointment> selectByPatientId(@Param("patientId") Long patientId);

    /**
     * 查询医生的预约列表（医生看到的患者预约）
     */
    @Select("SELECT a.*, u.real_name as patient_name, dep.name as department_name, " +
            "s.schedule_date, s.start_time, s.end_time " +
            "FROM appointment a " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN user u ON a.patient_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE d.user_id = #{doctorUserId} " +
            "ORDER BY s.schedule_date DESC, s.start_time DESC")
    List<Appointment> selectByDoctorUserId(@Param("doctorUserId") Long doctorUserId);

    /**
     * 查询待就诊的过期预约（用于定时任务）
     */
    @Select("SELECT a.* FROM appointment a " +
            "LEFT JOIN schedule s ON a.schedule_id = s.id " +
            "WHERE a.status = 'pending' AND s.schedule_date < #{today}")
    List<Appointment> selectExpiredPendingAppointments(@Param("today") LocalDate today);
}
