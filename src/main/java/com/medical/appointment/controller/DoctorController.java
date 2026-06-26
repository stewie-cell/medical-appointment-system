package com.medical.appointment.controller;

import com.medical.appointment.common.Result;
import com.medical.appointment.dto.DoctorRequest;
import com.medical.appointment.dto.DoctorUpdateRequest;
import com.medical.appointment.entity.Doctor;
import com.medical.appointment.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@Tag(name = "医生管理", description = "医生信息管理接口")
public class DoctorController {
    @Autowired
    private DoctorService doctorService;

    @PostMapping
    @Operation(summary = "添加医生（管理员）")
    public Result<Doctor> addDoctor(@Valid @RequestBody DoctorRequest request, @RequestAttribute String role) {
        if (!"admin".equals(role)) return Result.forbidden("仅管理员可操作");
        return Result.success("添加成功", doctorService.addDoctor(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新医生（管理员）")
    public Result<Doctor> updateDoctor(@PathVariable Long id, @Valid @RequestBody DoctorUpdateRequest request,
                                       @RequestAttribute String role) {
        if (!"admin".equals(role)) return Result.forbidden("仅管理员可操作");
        return Result.success("更新成功", doctorService.updateDoctor(id, request));
    }

    @GetMapping("/list")
    @Operation(summary = "获取所有医生列表")
    public Result<List<Doctor>> getAllDoctors() { return Result.success(doctorService.getAllDoctors()); }

    @GetMapping("/department/{departmentId}")
    @Operation(summary = "根据科室 ID 获取医生列表")
    public Result<List<Doctor>> getDoctorsByDepartment(@PathVariable Long departmentId) {
        return Result.success(doctorService.getDoctorsByDepartmentId(departmentId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 获取医生详情")
    public Result<Doctor> getDoctorById(@PathVariable Long id) { return Result.success(doctorService.getDoctorById(id)); }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除医生（管理员）")
    public Result<Void> deleteDoctor(@PathVariable Long id, @RequestAttribute String role) {
        if (!"admin".equals(role)) return Result.forbidden("仅管理员可操作");
        doctorService.deleteDoctor(id);
        return Result.success();
    }
}