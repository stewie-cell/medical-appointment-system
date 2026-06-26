package com.medical.appointment.service;

import com.medical.appointment.entity.Appointment;

import java.util.List;

/**
 * 预约服务接口
 */
public interface AppointmentService {

    /**
     * 创建预约
     */
    Appointment createAppointment(Long patientId, Long scheduleId);

    /**
     * 取消预约
     */
    void cancelAppointment(Long appointmentId, Long userId);

    /**
     * 查询患者的预约列表
     */
    List<Appointment> getAppointmentsByPatientId(Long patientId);

    /**
     * 查询医生的预约列表
     */
    List<Appointment> getAppointmentsByDoctorUserId(Long doctorUserId);

    /**
     * 根据ID查询预约
     */
    Appointment getAppointmentById(Long id);
}
