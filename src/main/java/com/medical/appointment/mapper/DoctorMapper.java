package com.medical.appointment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.appointment.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 医生 Mapper
 */
@Mapper
public interface DoctorMapper extends BaseMapper<Doctor> {

    /**
     * 根据科室ID查询医生列表（包含用户和科室信息）
     */
    @Select("SELECT d.*, u.username, u.real_name, dep.name as department_name " +
            "FROM doctor d " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE d.department_id = #{departmentId} " +
            "ORDER BY d.id ASC")
    List<Doctor> selectDoctorsByDepartmentId(@Param("departmentId") Long departmentId);

    /**
     * 查询所有医生列表（包含用户和科室信息）
     */
    @Select("SELECT d.*, u.username, u.real_name, dep.name as department_name " +
            "FROM doctor d " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "ORDER BY d.id ASC")
    List<Doctor> selectAllDoctors();

    /**
     * 根据ID查询医生详情（包含用户和科室信息）
     */
    @Select("SELECT d.*, u.username, u.real_name, dep.name as department_name " +
            "FROM doctor d " +
            "LEFT JOIN user u ON d.user_id = u.id " +
            "LEFT JOIN department dep ON d.department_id = dep.id " +
            "WHERE d.id = #{id}")
    Doctor selectDoctorById(@Param("id") Long id);
}
