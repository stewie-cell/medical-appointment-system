package com.medical.appointment.service.impl;

import com.medical.appointment.common.BusinessException;
import com.medical.appointment.dto.ScheduleRequest;
import com.medical.appointment.entity.Doctor;
import com.medical.appointment.entity.Schedule;
import com.medical.appointment.mapper.DoctorMapper;
import com.medical.appointment.mapper.ScheduleMapper;
import com.medical.appointment.service.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 排班服务实现
 */
@Service
public class ScheduleServiceImpl implements ScheduleService {

    private static final Logger log = LoggerFactory.getLogger(ScheduleServiceImpl.class);

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_KEY_PREFIX = "schedule:available:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Schedule createSchedule(ScheduleRequest request) {
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectById(request.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }

        // 检查排班冲突
        List<Schedule> existingSchedules = scheduleMapper.selectByDoctorIdAndDate(
                request.getDoctorId(), request.getScheduleDate());
        for (Schedule s : existingSchedules) {
            if (isTimeOverlap(s.getStartTime(), s.getEndTime(),
                    request.getStartTime(), request.getEndTime())) {
                throw new BusinessException("该时间段已有排班，请选择其他时间段");
            }
        }

        // 创建排班
        Schedule schedule = new Schedule();
        BeanUtils.copyProperties(request, schedule);
        schedule.setAvailableNumber(request.getTotalNumber());
        schedule.setVersion(0);
        scheduleMapper.insert(schedule);

        // 清除 Redis 缓存
        clearScheduleCache(request.getScheduleDate());

        log.info("创建排班: doctorId={}, date={}, time={}-{}",
                request.getDoctorId(), request.getScheduleDate(),
                request.getStartTime(), request.getEndTime());

        return schedule;
    }

    @Override
    public List<Schedule> getSchedulesByDoctorIdAndDate(Long doctorId, LocalDate date) {
        return scheduleMapper.selectByDoctorIdAndDate(doctorId, date);
    }

    @Override
    public List<Schedule> getSchedulesByDoctorId(Long doctorId) {
        return scheduleMapper.selectByDoctorId(doctorId);
    }

    @Override
    @Cacheable(value = "schedule:available", key = "#date", unless = "#result == null || #result.isEmpty()")
    public List<Schedule> getAvailableSchedulesByDate(LocalDate date) {
        log.info("从数据库查询可预约排班: date={}", date);
        return scheduleMapper.selectAvailableByDate(date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseAvailableNumber(Long scheduleId, Integer version) {
        // 使用乐观锁扣减号源
        int affected = scheduleMapper.decreaseAvailableNumber(scheduleId, version);
        if (affected > 0) {
            // 更新Redis缓存中的号源数
            updateScheduleCache(scheduleId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseAvailableNumber(Long scheduleId) {
        scheduleMapper.increaseAvailableNumber(scheduleId);
        // 更新Redis缓存中的号源数
        updateScheduleCache(scheduleId);
    }

    @Override
    public Schedule getScheduleById(Long id) {
        return scheduleMapper.selectById(id);
    }

    /**
     * 检查两个时间段是否重叠
     */
    private boolean isTimeOverlap(java.time.LocalTime start1, java.time.LocalTime end1,
                                  java.time.LocalTime start2, java.time.LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    /**
     * 清除Redis排班缓存
     */
    private void clearScheduleCache(LocalDate date) {
        String key = REDIS_KEY_PREFIX + date.toString();
        redisTemplate.delete(key);
        // 同时也清除Spring缓存
        clearAvailableScheduleCache(date);
    }

    /**
     * 更新Redis中某个排班的号源数
     */
    private void updateScheduleCache(Long scheduleId) {
        Schedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule != null) {
            String key = REDIS_KEY_PREFIX + schedule.getScheduleDate().toString();
            // 删除缓存，下次读取时重新加载
            redisTemplate.delete(key);
            clearAvailableScheduleCache(schedule.getScheduleDate());
        }
    }

    /**
     * 清除Spring @Cacheable 缓存
     */
    @CacheEvict(value = "schedule:available", key = "#date")
    public void clearAvailableScheduleCache(LocalDate date) {
        log.info("清除排班缓存: date={}", date);
    }
}
