package com.medical.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 就诊记录请求
 */
@Data
@Schema(description = "就诊记录请求")
public class MedicalRecordRequest {

    @NotNull(message = "预约ID不能为空")
    @Schema(description = "预约ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long appointmentId;

    @Schema(description = "诊断结果")
    private String diagnosis;

    @Schema(description = "处方")
    private String prescription;

    @Schema(description = "医生建议")
    private String doctorAdvice;
}
