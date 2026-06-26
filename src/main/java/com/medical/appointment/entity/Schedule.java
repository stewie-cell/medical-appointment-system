package com.medical.appointment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 排班实体
 */
@Data
@TableName("schedule")
public class Schedule {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("doctor_id")
    private Long doctorId;

    @TableField("schedule_date")
    private LocalDate scheduleDate;

    @TableField("start_time")
    private LocalTime startTime;

    @TableField("end_time")
    private LocalTime endTime;

    @TableField("total_number")
    private Integer totalNumber;

    @TableField("available_number")
    private Integer availableNumber;

    @Version
    private Integer version;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 非数据库字段：医生姓名 */
    @TableField(exist = false)
    private String doctorName;

    /** 非数据库字段：医生职称 */
    @TableField(exist = false)
    private String doctorTitle;

    /** 非数据库字段：科室名称 */
    @TableField(exist = false)
    private String departmentName;
}
