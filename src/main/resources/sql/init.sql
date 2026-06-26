-- ============================================================
-- 社区门诊预约挂号系统 - 数据库初始化脚本
-- ============================================================

CREATE DATABASE IF NOT EXISTS medical_appointment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE medical_appointment;

-- ===== 用户表 =====
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `role` VARCHAR(20) NOT NULL DEFAULT 'patient' COMMENT '角色：patient/doctor/admin',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`),
    KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ===== 科室表 =====
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(100) NOT NULL COMMENT '科室名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '科室描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- ===== 医生表 =====
DROP TABLE IF EXISTS `doctor`;
CREATE TABLE `doctor` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `department_id` BIGINT NOT NULL COMMENT '所属科室ID',
    `title` VARCHAR(50) DEFAULT NULL COMMENT '职称：主任医师/副主任医师/主治医师/住院医师',
    `intro` VARCHAR(500) DEFAULT NULL COMMENT '医生简介',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_department_id` (`department_id`),
    CONSTRAINT `fk_doctor_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_doctor_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- ===== 排班表 =====
DROP TABLE IF EXISTS `schedule`;
CREATE TABLE `schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `schedule_date` DATE NOT NULL COMMENT '排班日期',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `total_number` INT NOT NULL DEFAULT 0 COMMENT '总号源数',
    `available_number` INT NOT NULL DEFAULT 0 COMMENT '可用号源数',
    `version` INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_schedule_date` (`schedule_date`),
    KEY `idx_doctor_date` (`doctor_id`, `schedule_date`),
    CONSTRAINT `fk_schedule_doctor` FOREIGN KEY (`doctor_id`) REFERENCES `doctor` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

-- ===== 预约表 =====
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `patient_id` BIGINT NOT NULL COMMENT '患者用户ID',
    `schedule_id` BIGINT NOT NULL COMMENT '排班ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending-待就诊，completed-已就诊，cancelled-已取消',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_patient_id` (`patient_id`),
    KEY `idx_schedule_id` (`schedule_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_appointment_patient` FOREIGN KEY (`patient_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_appointment_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `schedule` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ===== 就诊记录表 =====
DROP TABLE IF EXISTS `medical_record`;
CREATE TABLE `medical_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `appointment_id` BIGINT NOT NULL COMMENT '预约ID',
    `diagnosis` TEXT COMMENT '诊断结果',
    `prescription` TEXT COMMENT '处方',
    `doctor_advice` TEXT COMMENT '医生建议',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_appointment_id` (`appointment_id`),
    CONSTRAINT `fk_record_appointment` FOREIGN KEY (`appointment_id`) REFERENCES `appointment` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='就诊记录表';


-- ============================================================
-- 初始化数据
-- ============================================================

-- 1. 创建管理员用户（密码：admin123，MD5加密：md5('admin123' + 'medical_salt')）
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `role`, `status`)
VALUES (1, 'admin', '5db51f2896f647b07034cf132bbda6cb', '系统管理员', 'admin', 1);

-- 2. 创建科室
INSERT INTO `department` (`id`, `name`, `description`) VALUES
(1, '内科', '内科是临床医学的专科，诊治各种内科疾病，包括呼吸系统、消化系统、心血管系统等疾病。'),
(2, '外科', '外科是临床医学的专科，主要处理需要通过手术治疗的疾病，包括普通外科、骨科等。');

-- 3. 创建医生用户
-- 医生1：张三（密码：123456）
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `id_card`, `phone`, `role`, `status`)
VALUES (2, 'zhangsan', '4fc9e71008fc4fd4d7463622d2c2ad71', '张三', '11010119900307663X', '13800000000', 'doctor', 1);

-- 医生2：李四（密码：123456）
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `id_card`, `phone`, `role`, `status`)
VALUES (3, 'lisi', '4fc9e71008fc4fd4d7463622d2c2ad71', '李四', '11010119900307663X', '13800000000', 'doctor', 1);

-- 4. 创建医生信息
INSERT INTO `doctor` (`id`, `user_id`, `department_id`, `title`, `intro`) VALUES
(1, 2, 1, '主任医师', '张三医生，内科主任医师，从事内科临床工作20余年，擅长呼吸系统疾病、消化系统疾病的诊治。'),
(2, 3, 2, '副主任医师', '李四医生，外科副主任医师，从事外科临床工作15年，擅长普通外科及骨科手术。');

-- 5. 创建测试患者用户（密码：123456）
INSERT INTO `user` (`id`, `username`, `password`, `real_name`, `id_card`, `phone`, `role`, `status`)
VALUES (4, 'wangwu', '4fc9e71008fc4fd4d7463622d2c2ad71', '王五', '11010119900307663X', '13800000000', 'patient', 1);

-- 6. 创建示例排班
-- 张三（医生ID=1）未来7天的排班
INSERT INTO `schedule` (`doctor_id`, `schedule_date`, `start_time`, `end_time`, `total_number`, `available_number`, `version`) VALUES
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '12:00:00', 30, 30, 0),
(1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00:00', '12:00:00', 30, 30, 0),
(1, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:00:00', '17:30:00', 20, 20, 0),
(1, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '08:00:00', '12:00:00', 30, 30, 0),
(1, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '08:00:00', '12:00:00', 30, 30, 0);

-- 李四（医生ID=2）未来7天的排班
INSERT INTO `schedule` (`doctor_id`, `schedule_date`, `start_time`, `end_time`, `total_number`, `available_number`, `version`) VALUES
(2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '12:00:00', 25, 25, 0),
(2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00:00', '17:30:00', 20, 20, 0),
(2, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '08:00:00', '12:00:00', 25, 25, 0),
(2, DATE_ADD(CURDATE(), INTERVAL 4 DAY), '14:00:00', '17:30:00', 20, 20, 0),
(2, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '08:00:00', '12:00:00', 25, 25, 0);
