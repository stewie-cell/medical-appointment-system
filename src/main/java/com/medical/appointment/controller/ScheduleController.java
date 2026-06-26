package com.medical.appointment.controller;

import com.medical.appointment.common.Result;
import com.medical.appointment.dto.ScheduleRequest;
import com.medical.appointment.entity.Doctor;
import com.medical.appointment.entity.Schedule;
import com.medical.appointment.service.DoctorService;
import com.medical.appointment.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@Tag(name = "排班管理", description = "医生排班查询与创建接口")
public class ScheduleController {
    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private DoctorService doctorService;

    @PostMapping
    @Operation(summary = "创建排班（管理员/医生）")
    public Result<Schedule> createSchedule(@Valid @RequestBody ScheduleRequest request,
                                           @RequestAttribute Long userId, @RequestAttribute String role) {
        if (!"admin".equals(role) && !"doctor".equals(role)) {
            return Result.forbidden("仅管理员或医生可操作");
        }
        // 医生只能为本人创建排班
        if ("doctor".equals(role)) {
            Doctor self = doctorService.getDoctorByUserId(userId);
            if (self == null || !self.getId().equals(request.getDoctorId())) {
                return Result.forbidden("医生只能为本人创建排班");
            }
        }
        return Result.success("创建成功", scheduleService.createSchedule(request));
    }

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "根据医生 ID 获取排班列表")
    public Result<List<Schedule>> getSchedulesByDoctor(@PathVariable Long doctorId) {
        return Result.success(scheduleService.getSchedulesByDoctorId(doctorId));
    }

    @GetMapping("/query")
    @Operation(summary = "按医生和日期查询排班")
    public Result<List<Schedule>> getSchedulesByDoctorAndDate(
            @RequestParam Long doctorId, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(scheduleService.getSchedulesByDoctorIdAndDate(doctorId, date));
    }

    @GetMapping("/available")
    @Operation(summary = "查询某日期的可预约排班")
    public Result<List<Schedule>> getAvailableSchedules(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(scheduleService.getAvailableSchedulesByDate(date));
    }
}