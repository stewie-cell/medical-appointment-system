package com.medical.appointment.service.impl;

import com.medical.appointment.common.BusinessException;
import com.medical.appointment.entity.Appointment;
import com.medical.appointment.entity.Schedule;
import com.medical.appointment.mapper.AppointmentMapper;
import com.medical.appointment.mapper.ScheduleMapper;
import com.medical.appointment.service.AppointmentService;
import com.medical.appointment.service.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 预约服务实现
 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_LOCK_KEY = "appointment:lock:schedule:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Appointment createAppointment(Long patientId, Long scheduleId) {
        String lockKey = REDIS_LOCK_KEY + scheduleId;

        // 使用Redis分布式锁防止并发（简单实现）
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "locked", 10, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }

        try {
            // 检查排班
            Schedule schedule = scheduleService.getScheduleById(scheduleId);
            if (schedule == null) {
                throw new BusinessException("排班不存在");
            }

            // 检查日期
            if (schedule.getScheduleDate().isBefore(LocalDate.now())) {
                throw new BusinessException("该排班已过期");
            }

            // 检查号源
            if (schedule.getAvailableNumber() <= 0) {
                throw new BusinessException("号源已满");
            }

            // 检查是否已预约过该排班
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Appointment> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(Appointment::getPatientId, patientId)
                    .eq(Appointment::getScheduleId, scheduleId)
                    .eq(Appointment::getStatus, "pending");
            if (appointmentMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("您已预约过该排班，请勿重复预约");
            }

            // 乐观锁扣减号源
            boolean success = scheduleService.decreaseAvailableNumber(scheduleId, schedule.getVersion());
            if (!success) {
                throw new BusinessException("号源已被抢完，请刷新后重试");
            }

            // 创建预约
            Appointment appointment = new Appointment();
            appointment.setPatientId(patientId);
            appointment.setScheduleId(scheduleId);
            appointment.setStatus("pending");
            appointmentMapper.insert(appointment);

            log.info("创建预约成功: patientId={}, scheduleId={}, appointmentId={}",
                    patientId, scheduleId, appointment.getId());

            return appointmentMapper.selectById(appointment.getId());
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointment(Long appointmentId, Long userId) {
        Appointment appointment = appointmentMapper.selectById(appointmentId);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        // 权限检查：只能取消自己的预约
        if (!appointment.getPatientId().equals(userId)) {
            throw new BusinessException("无权取消他人的预约");
        }

        // 检查状态
        if (!"pending".equals(appointment.getStatus())) {
            throw new BusinessException("当前预约状态不允许取消");
        }

        // 更新预约状态
        appointment.setStatus("cancelled");
        appointmentMapper.updateById(appointment);

        // 恢复号源
        scheduleService.increaseAvailableNumber(appointment.getScheduleId());

        log.info("取消预约成功: appointmentId={}", appointmentId);
    }

    @Override
    public List<Appointment> getAppointmentsByPatientId(Long patientId) {
        return appointmentMapper.selectByPatientId(patientId);
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorUserId(Long doctorUserId) {
        return appointmentMapper.selectByDoctorUserId(doctorUserId);
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentMapper.selectById(id);
    }
}
