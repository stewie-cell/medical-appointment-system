package com.medical.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 预约请求
 */
@Data
@Schema(description = "预约请求")
public class AppointmentRequest {

    @NotNull(message = "排班ID不能为空")
    @Schema(description = "排班ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long scheduleId;
}
