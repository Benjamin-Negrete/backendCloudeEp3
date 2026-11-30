package com.hospital.patient.service;

import com.hospital.patient.dto.HospitalAnalyticsDTO;
import com.hospital.patient.dto.PatientEventDTO;
import com.hospital.patient.messaging.KafkaEventProducer;
import com.hospital.patient.messaging.RabbitMQEventProducer;
import com.hospital.patient.model.Patient;
import com.hospital.patient.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final KafkaEventProducer kafkaEventProducer;
    private final RabbitMQEventProducer rabbitMQEventProducer;

    public PatientService(PatientRepository patientRepository, KafkaEventProducer kafkaEventProducer, RabbitMQEventProducer rabbitMQEventProducer) {
        this.patientRepository = patientRepository;
        this.kafkaEventProducer = kafkaEventProducer;
        this.rabbitMQEventProducer = rabbitMQEventProducer;
    }

    public List<Patient> findAll() { return patientRepository.findAll(); }

    public Patient findById(Long id) {
        return patientRepository.findById(id).orElseThrow(() -> new RuntimeException("Paciente no encontrado"));
    }

    public Patient findByEmail(String email) { return patientRepository.findPatientByEmail(email); }

    public Patient save(Patient patient) {
        boolean isNew = patient.getId() == null;
        String action = isNew ? "CREATED" : "UPDATED";
        Patient saved = patientRepository.save(patient);

        PatientEventDTO event = PatientEventDTO.builder()
                .id(saved.getId()).rut(saved.getRut()).firstName(saved.getFirstName())
                .lastName(saved.getLastName()).email(saved.getEmail()).action(action)
                .timestamp(LocalDateTime.now().toString()).source("patient-service")
                .traceId(UUID.randomUUID().toString()).build();

        try { rabbitMQEventProducer.publishMessage(event); } catch (Exception e) { log.error("RabbitMQ error: {}", e.getMessage()); }
        try { kafkaEventProducer.publishPatientEvent(event); } catch (Exception e) { log.error("Kafka T1 error: {}", e.getMessage()); }
        try {
            HospitalAnalyticsDTO analytics = HospitalAnalyticsDTO.builder()
                    .eventId("ANL-" + UUID.randomUUID().toString().substring(0, 8))
                    .eventType(isNew ? "PATIENT_ADMISSION" : "PATIENT_MODIFICATION")
                    .patientId(saved.getId()).patientAge(30).department("MEDICINA_GENERAL")
                    .priority("NORMAL").status("CONFIRMED").timestamp(LocalDateTime.now().toString()).build();
            kafkaEventProducer.publishAnalyticsMetric(analytics);
        } catch (Exception e) { log.error("Kafka T2 error: {}", e.getMessage()); }

        return saved;
    }

    public void deleteById(Long id) {
        Patient p = findById(id);
        patientRepository.deleteById(id);
        PatientEventDTO event = PatientEventDTO.builder().id(id).rut(p.getRut()).firstName(p.getFirstName())
                .lastName(p.getLastName()).email(p.getEmail()).action("DELETED")
                .timestamp(LocalDateTime.now().toString()).source("patient-service")
                .traceId(UUID.randomUUID().toString()).build();
        try { kafkaEventProducer.publishPatientEvent(event); } catch (Exception e) { log.error(e.getMessage()); }
        try { rabbitMQEventProducer.publishMessage(event); } catch (Exception e) { log.error(e.getMessage()); }
    }
}
