package com.medical.appointment.service.impl;

import com.medical.appointment.common.BusinessException;
import com.medical.appointment.dto.DoctorRequest;
import com.medical.appointment.dto.DoctorUpdateRequest;
import com.medical.appointment.entity.Department;
import com.medical.appointment.entity.Doctor;
import com.medical.appointment.entity.User;
import com.medical.appointment.mapper.DepartmentMapper;
import com.medical.appointment.mapper.DoctorMapper;
import com.medical.appointment.mapper.UserMapper;
import com.medical.appointment.service.DoctorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.util.List;

/**
 * 医生服务实现
 */
@Service
public class DoctorServiceImpl implements DoctorService {

    private static final Logger log = LoggerFactory.getLogger(DoctorServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "doctor:list", allEntries = true)
    public Doctor addDoctor(DoctorRequest request) {
        // 检查用户名是否已存在
        if (userMapper.countByUsername(request.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查科室是否存在
        Department department = departmentMapper.selectById(request.getDepartmentId());
        if (department == null) {
            throw new BusinessException("科室不存在");
        }

        // 1. 创建用户账号
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(md5Encrypt(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setIdCard(request.getIdCard());
        user.setPhone(request.getPhone());
        user.setRole("doctor");
        user.setStatus(1);
        userMapper.insert(user);

        // 2. 创建医生信息
        Doctor doctor = new Doctor();
        BeanUtils.copyProperties(request, doctor);
        doctor.setUserId(user.getId());
        doctorMapper.insert(doctor);

        log.info("添加医生: username={}, realName={}, department={}",
                request.getUsername(), request.getRealName(), department.getName());

        return doctorMapper.selectDoctorById(doctor.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "doctor:list", allEntries = true)
    public Doctor updateDoctor(Long id, DoctorUpdateRequest request) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }

        Department department = departmentMapper.selectById(request.getDepartmentId());
        if (department == null) {
            throw new BusinessException("科室不存在");
        }

        // 更新医生信息
        doctor.setDepartmentId(request.getDepartmentId());
        doctor.setTitle(request.getTitle());
        doctor.setIntro(request.getIntro());
        doctorMapper.updateById(doctor);

        // 更新关联用户信息
        User user = userMapper.selectById(doctor.getUserId());
        if (user != null) {
            user.setRealName(request.getRealName());
            user.setIdCard(request.getIdCard());
            user.setPhone(request.getPhone());
            userMapper.updateById(user);
        }

        log.info("更新医生: id={}, realName={}", id, request.getRealName());

        return doctorMapper.selectDoctorById(id);
    }

    @Override
    @Cacheable(value = "doctor:list", key = "#departmentId", unless = "#result == null || #result.isEmpty()")
    public List<Doctor> getDoctorsByDepartmentId(Long departmentId) {
        log.info("从数据库查询科室医生列表: departmentId={}", departmentId);
        return doctorMapper.selectDoctorsByDepartmentId(departmentId);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return doctorMapper.selectAllDoctors();
    }

    @Override
    public Doctor getDoctorById(Long id) {
        return doctorMapper.selectDoctorById(id);
    }

    @Override
    public Doctor getDoctorByUserId(Long userId) {
        return doctorMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Doctor>()
                        .eq(Doctor::getUserId, userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "doctor:list", allEntries = true)
    public void deleteDoctor(Long id) {
        Doctor doctor = doctorMapper.selectById(id);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }

        // 删除医生信息
        doctorMapper.deleteById(id);
        // 删除对应的用户账号
        userMapper.deleteById(doctor.getUserId());

        log.info("删除医生: id={}, userId={}", id, doctor.getUserId());
    }

    private String md5Encrypt(String password) {
        return DigestUtils.md5DigestAsHex((password + "medical_salt").getBytes());
    }
}
