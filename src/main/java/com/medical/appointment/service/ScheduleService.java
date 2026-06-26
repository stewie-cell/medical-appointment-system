package com.medical.appointment.service;

import com.medical.appointment.dto.ScheduleRequest;
import com.medical.appointment.entity.Schedule;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班服务接口
 */
public interface ScheduleService {

    /**
     * 创建排班
     */
    Schedule createSchedule(ScheduleRequest request);

    /**
     * 根据医生ID和日期查询排班
     */
    List<Schedule> getSchedulesByDoctorIdAndDate(Long doctorId, LocalDate date);

    /**
     * 根据医生ID查询所有排班
     */
    List<Schedule> getSchedulesByDoctorId(Long doctorId);

    /**
     * 根据日期查询可预约排班
     */
    List<Schedule> getAvailableSchedulesByDate(LocalDate date);

    /**
     * 扣减号源（乐观锁）
     */
    boolean decreaseAvailableNumber(Long scheduleId, Integer version);

    /**
     * 恢复号源
     */
    void increaseAvailableNumber(Long scheduleId);

    /**
     * 根据ID获取排班
     */
    Schedule getScheduleById(Long id);
}
