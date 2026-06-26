package com.medical.appointment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 医生更新请求（不修改登录账号与密码）
 */
@Data
@Schema(description = "医生更新请求")
public class DoctorUpdateRequest {

    @NotBlank(message = "真实姓名不能为空")
    @Schema(description = "真实姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String realName;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "手机号")
    private String phone;

    @NotNull(message = "科室ID不能为空")
    @Schema(description = "所属科室ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long departmentId;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "医生简介")
    private String intro;
}
