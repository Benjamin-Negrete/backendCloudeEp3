package com.hospital.analytics.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.analytics.dto.HospitalAnalyticsDTO;
import com.hospital.analytics.dto.PatientEventDTO;
import com.hospital.analytics.service.HospitalAnalyticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KafkaEventConsumer {
    private final HospitalAnalyticsService analyticsService;
    private final ObjectMapper objectMapper;

    public KafkaEventConsumer(HospitalAnalyticsService analyticsService, ObjectMapper objectMapper) {
        this.analyticsService = analyticsService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${hospital.kafka.topics.patient-events:hospital.patient.events}",
                   groupId = "${hospital.kafka.consumer-groups.patient:hospital-patient-consumer-group}",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumePatientEvent(@Payload Object raw,
                                    @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                    @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                    @Header(KafkaHeaders.OFFSET) long offset,
                                    @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {
        log.info("[KAFKA-CONSUMER-PATIENT] topic={}, partition={}, offset={}, key={}", topic, partition, offset, key);
        try {
            PatientEventDTO event = raw instanceof PatientEventDTO ? (PatientEventDTO) raw : objectMapper.convertValue(raw, PatientEventDTO.class);
            analyticsService.processPatientEvent(event, topic, partition, offset);
        } catch (Exception ex) { log.error("[KAFKA-CONSUMER-ERR] {}", ex.getMessage()); throw ex; }
    }

    @KafkaListener(topics = "${hospital.kafka.topics.analytics-stream:hospital.analytics.stream}",
                   groupId = "${hospital.kafka.consumer-groups.analytics:hospital-analytics-consumer-group}",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumeAnalyticsMetric(@Payload Object raw,
                                       @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                       @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                       @Header(KafkaHeaders.OFFSET) long offset) {
        try {
            HospitalAnalyticsDTO metric = raw instanceof HospitalAnalyticsDTO ? (HospitalAnalyticsDTO) raw : objectMapper.convertValue(raw, HospitalAnalyticsDTO.class);
            analyticsService.processAnalyticsMetric(metric, topic, partition, offset);
        } catch (Exception ex) { log.error("[KAFKA-ANALYTICS-ERR] {}", ex.getMessage()); throw ex; }
    }

    @KafkaListener(topics = "${hospital.kafka.topics.patient-events:hospital.patient.events}.DLT", groupId = "hospital-dlt-consumer-group")
    public void consumeDlt(@Payload Object raw, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic, @Header(KafkaHeaders.OFFSET) long offset) {
        log.error("[KAFKA-DLT] Mensaje en Dead Letter Topic '{}' offset={}: {}", topic, offset, raw);
    }
}
