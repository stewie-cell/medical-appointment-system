package com.medical.appointment.service;

import com.medical.appointment.entity.Appointment;
import com.medical.appointment.mapper.AppointmentMapper;
import com.medical.appointment.mapper.ScheduleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 定时任务服务
 * 每分钟检查过期预约并自动取消、释放号源
 */
@Service
public class ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskService.class);

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    /**
     * 每分钟执行一次
     * 检查过期（schedule_date < 今天）且状态为 pending 的预约，
     * 自动取消并恢复号源
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelExpiredAppointments() {
        LocalDate today = LocalDate.now();
        List<Appointment> expiredAppointments = appointmentMapper.selectExpiredPendingAppointments(today);

        if (expiredAppointments.isEmpty()) {
            return;
        }

        log.info("定时任务：发现 {} 条过期预约待处理", expiredAppointments.size());

        for (Appointment appointment : expiredAppointments) {
            try {
                // 更新预约状态为取消
                appointment.setStatus("cancelled");
                appointmentMapper.updateById(appointment);

                // 恢复号源
                scheduleMapper.increaseAvailableNumber(appointment.getScheduleId());

                log.info("自动取消过期预约: appointmentId={}, scheduleId={}",
                        appointment.getId(), appointment.getScheduleId());
            } catch (Exception e) {
                log.error("自动取消预约失败: appointmentId={}, error={}",
                        appointment.getId(), e.getMessage());
            }
        }
    }

    /**
     * 每天凌晨2点执行
     * 清理过期的日志或数据（预留）
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupTask() {
        log.info("定时清理任务执行...");
        // 预留：可添加数据清理逻辑
    }
}
