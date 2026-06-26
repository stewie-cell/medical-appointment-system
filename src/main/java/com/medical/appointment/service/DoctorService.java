package com.medical.appointment.service;

import com.medical.appointment.dto.DoctorRequest;
import com.medical.appointment.dto.DoctorUpdateRequest;
import com.medical.appointment.entity.Doctor;

import java.util.List;

/**
 * 医生服务接口
 */
public interface DoctorService {

    /**
     * 添加医生（创建用户账号+医生信息）
     */
    Doctor addDoctor(DoctorRequest request);

    /**
     * 更新医生信息（不修改登录账号与密码）
     */
    Doctor updateDoctor(Long id, DoctorUpdateRequest request);

    /**
     * 根据科室ID查询医生列表
     */
    List<Doctor> getDoctorsByDepartmentId(Long departmentId);

    /**
     * 查询所有医生
     */
    List<Doctor> getAllDoctors();

    /**
     * 根据ID查询医生
     */
    Doctor getDoctorById(Long id);

    /**
     * 根据用户ID查询医生
     */
    Doctor getDoctorByUserId(Long userId);

    /**
     * 删除医生
     */
    void deleteDoctor(Long id);
}
