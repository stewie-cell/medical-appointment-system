package com.medical.appointment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@TableName("appointment")
public class Appointment {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("patient_id")
    private Long patientId;

    @TableField("schedule_id")
    private Long scheduleId;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 非数据库字段：医生姓名 */
    @TableField(exist = false)
    private String doctorName;

    /** 非数据库字段：科室名称 */
    @TableField(exist = false)
    private String departmentName;

    /** 非数据库字段：排班日期 */
    @TableField(exist = false)
    private String scheduleDate;

    /** 非数据库字段：开始时间 */
    @TableField(exist = false)
    private String startTime;

    /** 非数据库字段：结束时间 */
    @TableField(exist = false)
    private String endTime;

    /** 非数据库字段：患者姓名 */
    @TableField(exist = false)
    private String patientName;
}
