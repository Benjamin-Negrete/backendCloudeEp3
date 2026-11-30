package com.hospital.admin.controller;

import com.hospital.admin.dto.*;
import com.hospital.admin.service.RabbitMQAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/rabbitmq")
@Tag(name = "RabbitMQ Admin", description = "Administración de Colas, Exchanges y Bindings de RabbitMQ")
public class RabbitMQAdminController {
    private final RabbitMQAdminService svc;
    public RabbitMQAdminController(RabbitMQAdminService svc) { this.svc = svc; }

    @PostMapping("/queues")
    @Operation(summary = "Crear cola con soporte DLQ")
    public ResponseEntity<ApiResponseDTO<String>> createQueue(@RequestBody QueueRequestDTO req) {
        try { svc.createQueue(req); return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDTO<>(true, 201, "Cola creada", req.getName(), 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @DeleteMapping("/queues/{name}")
    @Operation(summary = "Eliminar cola")
    public ResponseEntity<ApiResponseDTO<String>> deleteQueue(@PathVariable String name) {
        try { svc.deleteQueue(name); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Cola eliminada", name, 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @PostMapping("/exchanges")
    @Operation(summary = "Crear exchange")
    public ResponseEntity<ApiResponseDTO<String>> createExchange(@RequestBody ExchangeRequestDTO req) {
        try { svc.createExchange(req); return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDTO<>(true, 201, "Exchange creado", req.getName(), 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @DeleteMapping("/exchanges/{name}")
    @Operation(summary = "Eliminar exchange")
    public ResponseEntity<ApiResponseDTO<String>> deleteExchange(@PathVariable String name) {
        try { svc.deleteExchange(name); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Exchange eliminado", name, 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @PostMapping("/bindings")
    @Operation(summary = "Crear binding")
    public ResponseEntity<ApiResponseDTO<String>> createBinding(@RequestBody BindingRequestDTO req) {
        try { svc.createBinding(req); return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDTO<>(true, 201, "Binding creado", req.getQueueName(), 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @DeleteMapping("/bindings")
    @Operation(summary = "Eliminar binding")
    public ResponseEntity<ApiResponseDTO<String>> removeBinding(@RequestBody BindingRequestDTO req) {
        try { svc.removeBinding(req); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Binding eliminado", req.getQueueName(), 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }
}
