package com.medical.appointment.service;

import com.medical.appointment.dto.DepartmentRequest;
import com.medical.appointment.entity.Department;

import java.util.List;

/**
 * 科室服务接口
 */
public interface DepartmentService {

    /**
     * 获取所有科室列表
     */
    List<Department> getAllDepartments();

    /**
     * 根据ID获取科室
     */
    Department getDepartmentById(Long id);

    /**
     * 新增科室
     */
    Department createDepartment(DepartmentRequest request);

    /**
     * 更新科室
     */
    Department updateDepartment(Long id, DepartmentRequest request);

    /**
     * 删除科室
     */
    void deleteDepartment(Long id);
}
