package com.medical.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.appointment.entity.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * 科室 Mapper
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}
