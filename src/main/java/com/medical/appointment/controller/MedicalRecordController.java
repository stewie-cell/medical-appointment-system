package com.medical.appointment.controller;

import com.medical.appointment.common.Result;
import com.medical.appointment.dto.MedicalRecordRequest;
import com.medical.appointment.entity.MedicalRecord;
import com.medical.appointment.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/record")
@Tag(name = "就诊记录管理", description = "就诊记录填写与查询接口")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @PostMapping
    @Operation(summary = "填写就诊记录（医生）")
    public Result<MedicalRecord> createRecord(@Valid @RequestBody MedicalRecordRequest request,
                                               @RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"doctor".equals(role)) return Result.forbidden("仅医生可填写就诊记录");
        return Result.success("填写成功", medicalRecordService.createMedicalRecord(request, userId));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的就诊记录（患者）")
    public Result<List<MedicalRecord>> getMyRecords(@RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"patient".equals(role)) return Result.forbidden("仅患者可查看自己的就诊记录");
        return Result.success(medicalRecordService.getRecordsByPatientId(userId));
    }

    @GetMapping("/doctor/list")
    @Operation(summary = "获取我的诊疗记录列表（医生）")
    public Result<List<MedicalRecord>> getDoctorRecords(@RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"doctor".equals(role)) return Result.forbidden("仅医生可查看");
        return Result.success(medicalRecordService.getRecordsByDoctorUserId(userId));
    }
}