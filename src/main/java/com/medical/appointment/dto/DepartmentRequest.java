package com.medical.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 科室请求
 */
@Data
@Schema(description = "科室请求")
public class DepartmentRequest {

    @NotBlank(message = "科室名称不能为空")
    @Schema(description = "科室名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "科室描述")
    private String description;
}
