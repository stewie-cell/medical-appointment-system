package com.medical.appointment.controller;

import com.medical.appointment.common.Result;
import com.medical.appointment.dto.AppointmentRequest;
import com.medical.appointment.entity.Appointment;
import com.medical.appointment.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/appointment")
@Tag(name = "预约管理", description = "预约挂号、查询与取消接口")
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "创建预约（患者）")
    public Result<Appointment> createAppointment(@Valid @RequestBody AppointmentRequest request,
                                                  @RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"patient".equals(role)) return Result.forbidden("仅患者可预约");
        return Result.success("预约成功", appointmentService.createAppointment(userId, request.getScheduleId()));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的预约列表（患者）")
    public Result<List<Appointment>> getMyAppointments(@RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"patient".equals(role)) return Result.forbidden("仅患者可查看自己的预约");
        return Result.success(appointmentService.getAppointmentsByPatientId(userId));
    }

    @GetMapping("/doctor/list")
    @Operation(summary = "获取待就诊患者列表（医生）")
    public Result<List<Appointment>> getDoctorAppointments(@RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"doctor".equals(role)) return Result.forbidden("仅医生可查看");
        return Result.success(appointmentService.getAppointmentsByDoctorUserId(userId));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消预约（患者）")
    public Result<Void> cancelAppointment(@PathVariable Long id, @RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"patient".equals(role)) return Result.forbidden("仅患者可取消预约");
        appointmentService.cancelAppointment(id, userId);
        return Result.success();
    }
}