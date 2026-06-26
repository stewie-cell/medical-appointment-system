package com.medical.appointment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 排班请求
 */
@Data
@Schema(description = "排班请求")
public class ScheduleRequest {

    @NotNull(message = "医生ID不能为空")
    @Schema(description = "医生ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long doctorId;

    @NotNull(message = "排班日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "排班日期", example = "2024-01-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate scheduleDate;

    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "HH:mm:ss")
    @Schema(description = "开始时间", example = "08:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "HH:mm:ss")
    @Schema(description = "结束时间", example = "12:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime endTime;

    @NotNull(message = "总号源数不能为空")
    @Schema(description = "总号源数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalNumber;
}
