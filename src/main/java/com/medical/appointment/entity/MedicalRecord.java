package com.medical.appointment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 就诊记录实体
 */
@Data
@TableName("medical_record")
public class MedicalRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("appointment_id")
    private Long appointmentId;

    private String diagnosis;

    private String prescription;

    @TableField("doctor_advice")
    private String doctorAdvice;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 非数据库字段：患者姓名 */
    @TableField(exist = false)
    private String patientName;

    /** 非数据库字段：医生姓名 */
    @TableField(exist = false)
    private String doctorName;

    /** 非数据库字段：科室名称 */
    @TableField(exist = false)
    private String departmentName;

    /** 非数据库字段：排班日期 */
    @TableField(exist = false)
    private String scheduleDate;
}
