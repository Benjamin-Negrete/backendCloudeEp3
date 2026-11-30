package com.hospital.patient.messaging;

import com.hospital.patient.dto.HospitalAnalyticsDTO;
import com.hospital.patient.dto.PatientEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class KafkaEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${hospital.kafka.topics.patient-events:hospital.patient.events}")
    private String patientEventsTopic;

    @Value("${hospital.kafka.topics.analytics-stream:hospital.analytics.stream}")
    private String analyticsStreamTopic;

    public KafkaEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, Object>> publishPatientEvent(PatientEventDTO event) {
        String key = event.getRut() != null ? event.getRut() : String.valueOf(event.getId());
        log.info("[KAFKA-PRODUCER] Publicando evento paciente topic='{}' key='{}'", patientEventsTopic, key);
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(patientEventsTopic, key, event);
        future.whenComplete((r, ex) -> {
            if (ex == null) log.info("[KAFKA-OK] topic={}, partition={}, offset={}", r.getRecordMetadata().topic(), r.getRecordMetadata().partition(), r.getRecordMetadata().offset());
            else log.error("[KAFKA-ERR] {}", ex.getMessage());
        });
        return future;
    }

    public CompletableFuture<SendResult<String, Object>> publishAnalyticsMetric(HospitalAnalyticsDTO metric) {
        String key = metric.getEventId();
        log.info("[KAFKA-PRODUCER] Publicando metrica analitica topic='{}'", analyticsStreamTopic);
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(analyticsStreamTopic, key, metric);
        future.whenComplete((r, ex) -> {
            if (ex == null) log.info("[KAFKA-ANALYTICS-OK] partition={}, offset={}", r.getRecordMetadata().partition(), r.getRecordMetadata().offset());
            else log.error("[KAFKA-ANALYTICS-ERR] {}", ex.getMessage());
        });
        return future;
    }
}
