package com.hospital.analytics.controller;

import com.hospital.analytics.dto.ApiResponseDTO;
import com.hospital.analytics.dto.HospitalAnalyticsDTO;
import com.hospital.analytics.dto.PatientEventDTO;
import com.hospital.analytics.service.HospitalAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Analytics & Streaming", description = "Monitoreo en tiempo real de eventos Kafka")
public class AnalyticsController {
    private final HospitalAnalyticsService svc;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AnalyticsController(HospitalAnalyticsService svc, KafkaTemplate<String, Object> kafkaTemplate) {
        this.svc = svc;
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping("/stats")
    @Operation(summary = "Resumen analítico en tiempo real")
    public ResponseEntity<ApiResponseDTO<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", svc.getAnalyticsSummary(), 1L));
    }

    @GetMapping("/events")
    @Operation(summary = "Últimos eventos de pacientes procesados desde Kafka")
    public ResponseEntity<ApiResponseDTO<List<PatientEventDTO>>> getEvents() {
        List<PatientEventDTO> e = svc.getRecentPatientEvents();
        return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", e, (long) e.size()));
    }

    @GetMapping("/metrics")
    @Operation(summary = "Métricas analíticas en streaming")
    public ResponseEntity<ApiResponseDTO<List<HospitalAnalyticsDTO>>> getMetrics() {
        List<HospitalAnalyticsDTO> m = svc.getRecentAnalyticsMetrics();
        return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", m, (long) m.size()));
    }

    @PostMapping("/simulate")
    @Operation(summary = "Simular evento analítico en Kafka")
    public ResponseEntity<ApiResponseDTO<HospitalAnalyticsDTO>> simulate(
            @RequestParam(defaultValue = "URGENCIAS") String department,
            @RequestParam(defaultValue = "ALTA") String priority,
            @RequestParam(defaultValue = "35") Integer patientAge) {
        HospitalAnalyticsDTO metric = HospitalAnalyticsDTO.builder()
                .eventId("ANL-" + UUID.randomUUID().toString().substring(0, 8))
                .eventType("STREAMING_SIMULATED").department(department).priority(priority)
                .patientAge(patientAge).status("PROCESSED").timestamp(LocalDateTime.now().toString()).build();
        kafkaTemplate.send("hospital.analytics.stream", metric.getEventId(), metric);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new ApiResponseDTO<>(true, 202, "Evento publicado", metric, 1L));
    }
}
