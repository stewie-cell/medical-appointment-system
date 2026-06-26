package com.medical.appointment.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置
 */
@Configuration
public class RabbitMQConfig {

    /**
     * 预约通知队列
     */
    public static final String APPOINTMENT_QUEUE = "appointment.queue";

    /**
     * 取消预约通知队列
     */
    public static final String APPOINTMENT_CANCEL_QUEUE = "appointment.cancel.queue";

    @Bean
    public Queue appointmentQueue() {
        return new Queue(APPOINTMENT_QUEUE, true);
    }

    @Bean
    public Queue appointmentCancelQueue() {
        return new Queue(APPOINTMENT_CANCEL_QUEUE, true);
    }
}
