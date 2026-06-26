package com.medical.appointment.controller;

import com.medical.appointment.common.Result;
import com.medical.appointment.dto.DepartmentRequest;
import com.medical.appointment.entity.Department;
import com.medical.appointment.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/department")
@Tag(name = "科室管理", description = "科室信息 CRUD 接口")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/list")
    @Operation(summary = "获取科室列表")
    public Result<List<Department>> getAllDepartments() { return Result.success(departmentService.getAllDepartments()); }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 获取科室详情")
    public Result<Department> getDepartmentById(@PathVariable Long id) { return Result.success(departmentService.getDepartmentById(id)); }

    @PostMapping
    @Operation(summary = "新增科室（管理员）")
    public Result<Department> createDepartment(@Valid @RequestBody DepartmentRequest request, @RequestAttribute String role) {
        if (!"admin".equals(role)) return Result.forbidden("仅管理员可操作");
        return Result.success("新增成功", departmentService.createDepartment(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新科室（管理员）")
    public Result<Department> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request, @RequestAttribute String role) {
        if (!"admin".equals(role)) return Result.forbidden("仅管理员可操作");
        return Result.success("更新成功", departmentService.updateDepartment(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除科室（管理员）")
    public Result<Void> deleteDepartment(@PathVariable Long id, @RequestAttribute String role) {
        if (!"admin".equals(role)) return Result.forbidden("仅管理员可操作");
        departmentService.deleteDepartment(id);
        return Result.success();
    }
}