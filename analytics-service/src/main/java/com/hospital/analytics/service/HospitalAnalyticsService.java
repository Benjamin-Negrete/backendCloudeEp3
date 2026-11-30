package com.hospital.analytics.service;

import com.hospital.analytics.dto.HospitalAnalyticsDTO;
import com.hospital.analytics.dto.PatientEventDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class HospitalAnalyticsService {
    private final AtomicLong totalEventsProcessed = new AtomicLong(0);
    private final AtomicLong totalPatientsRegistered = new AtomicLong(0);
    private final AtomicLong totalPatientsUpdated = new AtomicLong(0);
    private final AtomicLong totalMetricsReceived = new AtomicLong(0);
    private final List<PatientEventDTO> recentPatientEvents = new CopyOnWriteArrayList<>();
    private final List<HospitalAnalyticsDTO> recentAnalyticsMetrics = new CopyOnWriteArrayList<>();
    private final Map<String, Integer> departmentCounts = new ConcurrentHashMap<>();

    public void processPatientEvent(PatientEventDTO event, String topic, int partition, long offset) {
        totalEventsProcessed.incrementAndGet();
        if ("CREATED".equalsIgnoreCase(event.getAction())) totalPatientsRegistered.incrementAndGet();
        else if ("UPDATED".equalsIgnoreCase(event.getAction())) totalPatientsUpdated.incrementAndGet();
        if (recentPatientEvents.size() >= 50) recentPatientEvents.remove(0);
        recentPatientEvents.add(event);
        log.info("[ANALYTICS] Evento procesado: rut={}, action={}, partition={}, offset={}", event.getRut(), event.getAction(), partition, offset);
    }

    public void processAnalyticsMetric(HospitalAnalyticsDTO metric, String topic, int partition, long offset) {
        totalMetricsReceived.incrementAndGet();
        if (metric.getDepartment() != null) departmentCounts.merge(metric.getDepartment(), 1, Integer::sum);
        if (recentAnalyticsMetrics.size() >= 50) recentAnalyticsMetrics.remove(0);
        recentAnalyticsMetrics.add(metric);
    }

    public Map<String, Object> getAnalyticsSummary() {
        Map<String, Object> s = new HashMap<>();
        s.put("totalEventsProcessed", totalEventsProcessed.get());
        s.put("totalPatientsRegistered", totalPatientsRegistered.get());
        s.put("totalPatientsUpdated", totalPatientsUpdated.get());
        s.put("totalMetricsReceived", totalMetricsReceived.get());
        s.put("departmentCounts", departmentCounts);
        return s;
    }

    public List<PatientEventDTO> getRecentPatientEvents() { return Collections.unmodifiableList(recentPatientEvents); }
    public List<HospitalAnalyticsDTO> getRecentAnalyticsMetrics() { return Collections.unmodifiableList(recentAnalyticsMetrics); }
}
