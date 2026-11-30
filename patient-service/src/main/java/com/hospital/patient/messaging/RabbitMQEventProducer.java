package com.hospital.patient.messaging;

import com.hospital.patient.dto.PatientEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RabbitMQEventProducer {

    private final RabbitTemplate rabbitTemplate;

    @Value("${hospital.rabbitmq.exchange:hospital.patient.exchange}")
    private String exchange;

    @Value("${hospital.rabbitmq.routing-key:hospital.patient.rk}")
    private String routingKey;

    public RabbitMQEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishMessage(PatientEventDTO event) {
        try {
            log.info("[RABBITMQ-PRODUCER] Exchange='{}' RK='{}': {}", exchange, routingKey, event.getAction());
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
            log.info("[RABBITMQ-OK] Mensaje entregado");
        } catch (Exception ex) {
            log.error("[RABBITMQ-ERR] {}", ex.getMessage());
        }
    }
}
