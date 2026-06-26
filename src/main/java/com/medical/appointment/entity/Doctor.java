package com.medical.appointment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 医生实体
 */
@Data
@TableName("doctor")
public class Doctor {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("department_id")
    private Long departmentId;

    private String title;

    private String intro;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 非数据库字段：关联的用户名 */
    @TableField(exist = false)
    private String username;

    /** 非数据库字段：关联的真实姓名 */
    @TableField(exist = false)
    private String realName;

    /** 非数据库字段：关联的科室名称 */
    @TableField(exist = false)
    private String departmentName;
}
