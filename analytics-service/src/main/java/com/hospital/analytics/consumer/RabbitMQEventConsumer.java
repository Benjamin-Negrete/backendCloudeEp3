package com.hospital.analytics.consumer;

import com.hospital.analytics.dto.PatientEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RabbitMQEventConsumer {

    @RabbitListener(queues = "${hospital.rabbitmq.queue:hospital.patient.queue}")
    public void consumePatientQueue(PatientEventDTO event) {
        log.info("[RABBITMQ-CONSUMER] Mensaje recibido: rut={}, action={}", event.getRut(), event.getAction());
        if (event == null || event.getRut() == null) {
            log.warn("[RABBITMQ-INVALID] Payload incompleto");
            throw new IllegalArgumentException("Payload invalido");
        }
        log.info("[RABBITMQ-OK] Procesado: {}", event.getRut());
    }

    @RabbitListener(queues = "${hospital.rabbitmq.dlq:hospital.patient.dlq}")
    public void consumeDlq(PatientEventDTO dead) {
        log.error("[RABBITMQ-DLQ] Mensaje no entregado: {}", dead);
    }
}
