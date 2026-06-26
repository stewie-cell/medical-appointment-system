package com.medical.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.appointment.common.BusinessException;
import com.medical.appointment.dto.DepartmentRequest;
import com.medical.appointment.entity.Department;
import com.medical.appointment.mapper.DepartmentMapper;
import com.medical.appointment.service.DepartmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 科室服务实现
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentServiceImpl.class);

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    @Cacheable(value = "department:list", unless = "#result == null || #result.isEmpty()")
    public List<Department> getAllDepartments() {
        log.info("从数据库查询科室列表");
        return departmentMapper.selectList(
                new LambdaQueryWrapper<Department>().orderByAsc(Department::getId));
    }

    @Override
    @Cacheable(value = "department:detail", key = "#id", unless = "#result == null")
    public Department getDepartmentById(Long id) {
        return departmentMapper.selectById(id);
    }

    @Override
    @CacheEvict(value = {"department:list", "department:detail"}, allEntries = true)
    public Department createDepartment(DepartmentRequest request) {
        // 检查科室名是否已存在
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getName, request.getName());
        if (departmentMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("科室名称已存在");
        }

        Department department = new Department();
        BeanUtils.copyProperties(request, department);
        departmentMapper.insert(department);

        log.info("新增科室: {}", department.getName());
        return department;
    }

    @Override
    @CacheEvict(value = {"department:list", "department:detail"}, allEntries = true)
    public Department updateDepartment(Long id, DepartmentRequest request) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("科室不存在");
        }

        // 检查科室名是否与其他科室冲突
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Department::getName, request.getName()).ne(Department::getId, id);
        if (departmentMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("科室名称已被其他科室使用");
        }

        BeanUtils.copyProperties(request, department);
        departmentMapper.updateById(department);

        log.info("更新科室: id={}, name={}", id, department.getName());
        return department;
    }

    @Override
    @CacheEvict(value = {"department:list", "department:detail"}, allEntries = true)
    public void deleteDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("科室不存在");
        }
        departmentMapper.deleteById(id);
        log.info("删除科室: id={}, name={}", id, department.getName());
    }
}
