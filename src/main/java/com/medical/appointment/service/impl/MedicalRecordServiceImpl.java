package com.medical.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.appointment.common.BusinessException;
import com.medical.appointment.dto.MedicalRecordRequest;
import com.medical.appointment.entity.Appointment;
import com.medical.appointment.entity.Doctor;
import com.medical.appointment.entity.MedicalRecord;
import com.medical.appointment.entity.Schedule;
import com.medical.appointment.mapper.AppointmentMapper;
import com.medical.appointment.mapper.DoctorMapper;
import com.medical.appointment.mapper.MedicalRecordMapper;
import com.medical.appointment.mapper.ScheduleMapper;
import com.medical.appointment.service.MedicalRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 就诊记录服务实现
 */
@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private static final Logger log = LoggerFactory.getLogger(MedicalRecordServiceImpl.class);

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private ScheduleMapper scheduleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MedicalRecord createMedicalRecord(MedicalRecordRequest request, Long doctorUserId) {
        // 检查预约是否存在
        Appointment appointment = appointmentMapper.selectById(request.getAppointmentId());
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        // 检查该预约是否属于当前医生
        Doctor doctor = doctorMapper.selectOne(
                new LambdaQueryWrapper<Doctor>()
                        .eq(Doctor::getUserId, doctorUserId));
        if (doctor == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 验证该预约的排班是否属于该医生
        Schedule schedule = scheduleMapper.selectById(appointment.getScheduleId());
        if (schedule == null || !schedule.getDoctorId().equals(doctor.getId())) {
            throw new BusinessException("该预约不属于您的接诊范围");
        }

        // 检查是否已填写过病历
        MedicalRecord existingRecord = medicalRecordMapper.selectByAppointmentId(request.getAppointmentId());
        if (existingRecord != null) {
            throw new BusinessException("该预约已填写就诊记录");
        }

        // 检查预约状态
        if (!"pending".equals(appointment.getStatus())) {
            throw new BusinessException("当前预约状态不允许填写就诊记录");
        }

        // 创建就诊记录
        MedicalRecord record = new MedicalRecord();
        BeanUtils.copyProperties(request, record);
        medicalRecordMapper.insert(record);

        // 更新预约状态为已就诊
        appointment.setStatus("completed");
        appointmentMapper.updateById(appointment);

        log.info("创建就诊记录成功: appointmentId={}, doctorUserId={}",
                request.getAppointmentId(), doctorUserId);

        return record;
    }

    @Override
    public List<MedicalRecord> getRecordsByPatientId(Long patientId) {
        return medicalRecordMapper.selectByPatientId(patientId);
    }

    @Override
    public List<MedicalRecord> getRecordsByDoctorUserId(Long doctorUserId) {
        return medicalRecordMapper.selectByDoctorUserId(doctorUserId);
    }
}
