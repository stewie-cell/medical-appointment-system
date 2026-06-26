package com.medical.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.appointment.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * 排班 Mapper
 */
@Mapper
public interface ScheduleMapper extends BaseMapper<Schedule> {

    /**
     * 根据医生ID和日期查询排班
     */
    @Select("SELECT s.*, u.real_name as doctor_name, d.title as doctor_title, dep.name as department_name " +
            "FROM schedule s " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE s.doctor_id = #{doctorId} AND s.schedule_date = #{scheduleDate} " +
            "ORDER BY s.start_time ASC")
    List<Schedule> selectByDoctorIdAndDate(@Param("doctorId") Long doctorId,
                                           @Param("scheduleDate") LocalDate scheduleDate);

    /**
     * 根据医生ID查询排班列表
     */
    @Select("SELECT s.*, u.real_name as doctor_name, d.title as doctor_title, dep.name as department_name " +
            "FROM schedule s " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE s.doctor_id = #{doctorId} " +
            "ORDER BY s.schedule_date ASC, s.start_time ASC")
    List<Schedule> selectByDoctorId(@Param("doctorId") Long doctorId);

    /**
     * 根据日期查询可预约排班
     */
    @Select("SELECT s.*, u.real_name as doctor_name, d.title as doctor_title, dep.name as department_name " +
            "FROM schedule s " +
            "LEFT JOIN doctor d ON s.doctor_id = d.id " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE s.schedule_date = #{scheduleDate} AND s.available_number > 0 " +
            "ORDER BY s.doctor_id ASC, s.start_time ASC")
    List<Schedule> selectAvailableByDate(@Param("scheduleDate") LocalDate scheduleDate);

    /**
     * 扣减可用号源（乐观锁）
     */
    @Update("UPDATE schedule SET available_number = available_number - 1, version = version + 1 " +
            "WHERE id = #{id} AND available_number > 0 AND version = #{version}")
    int decreaseAvailableNumber(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 恢复可用号源
     */
    @Update("UPDATE schedule SET available_number = available_number + 1 " +
            "WHERE id = #{id}")
    int increaseAvailableNumber(@Param("id") Long id);

    /**
     * 查询过期未就诊的排班（用于定时任务）
     */
    @Select("SELECT s.* FROM schedule s " +
            "WHERE s.schedule_date < #{today} AND s.available_number < s.total_number")
    List<Schedule> selectExpiredSchedules(@Param("today") LocalDate today);
}
