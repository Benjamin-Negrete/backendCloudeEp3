package com.hospital.patient.controller;

import com.hospital.patient.dto.ApiResponseDTO;
import com.hospital.patient.model.Patient;
import com.hospital.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patients")
@Tag(name = "Patients", description = "CRUD de pacientes con eventos Kafka y RabbitMQ")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) { this.patientService = patientService; }

    @GetMapping
    @Operation(summary = "Listar pacientes")
    public ResponseEntity<ApiResponseDTO<List<Patient>>> list() {
        List<Patient> patients = patientService.findAll();
        if (patients.isEmpty()) return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponseDTO<>(false, 204, "Sin pacientes", null, 0L));
        return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", patients, (long) patients.size()));
    }

    @PostMapping
    @Operation(summary = "Registrar paciente (produce a Kafka y RabbitMQ)")
    public ResponseEntity<ApiResponseDTO<Patient>> save(@RequestBody Patient patient) {
        try {
            Patient saved = patientService.save(patient);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDTO<>(true, 201, "Paciente creado", saved, 1L));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponseDTO<>(false, 500, "Error: " + e.getMessage(), null, 0L));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar paciente")
    public ResponseEntity<ApiResponseDTO<Patient>> update(@PathVariable Long id, @RequestBody Patient data) {
        try {
            Patient existing = patientService.findById(id);
            existing.setRut(data.getRut()); existing.setFirstName(data.getFirstName());
            existing.setLastName(data.getLastName()); existing.setBirthDate(data.getBirthDate());
            existing.setEmail(data.getEmail());
            Patient updated = patientService.save(existing);
            return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Paciente actualizado", updated, 1L));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponseDTO<>(false, 404, "No encontrado", null, 0L));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar paciente")
    public ResponseEntity<ApiResponseDTO<String>> delete(@PathVariable Long id) {
        try {
            patientService.deleteById(id);
            return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Paciente eliminado", "ID: " + id, 1L));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponseDTO<>(false, 404, "No encontrado", null, 0L));
        }
    }
}
