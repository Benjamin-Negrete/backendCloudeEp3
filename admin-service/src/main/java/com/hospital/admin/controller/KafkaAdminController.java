package com.hospital.admin.controller;

import com.hospital.admin.dto.ApiResponseDTO;
import com.hospital.admin.dto.TopicRequestDTO;
import com.hospital.admin.dto.TopicResponseDTO;
import com.hospital.admin.service.KafkaAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/kafka")
@Tag(name = "Kafka Admin", description = "Administración de Tópicos y Consumer Groups de Kafka")
public class KafkaAdminController {
    private final KafkaAdminService svc;
    public KafkaAdminController(KafkaAdminService svc) { this.svc = svc; }

    @PostMapping("/topics")
    @Operation(summary = "Crear tópico Kafka")
    public ResponseEntity<ApiResponseDTO<String>> createTopic(@RequestBody TopicRequestDTO req) {
        try { svc.createTopic(req); return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDTO<>(true, 201, "Tópico creado", req.getTopicName(), 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @GetMapping("/topics")
    @Operation(summary = "Listar tópicos")
    public ResponseEntity<ApiResponseDTO<List<TopicResponseDTO>>> listTopics() {
        try { List<TopicResponseDTO> t = svc.listTopics(); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", t, (long) t.size())); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @GetMapping("/topics/{name}")
    @Operation(summary = "Detalle de tópico")
    public ResponseEntity<ApiResponseDTO<TopicResponseDTO>> describeTopic(@PathVariable String name) {
        try { return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", svc.describeTopic(name), 1L)); }
        catch (Exception e) { return ResponseEntity.status(404).body(new ApiResponseDTO<>(false, 404, e.getMessage(), null, 0L)); }
    }

    @PutMapping("/topics/{name}/partitions")
    @Operation(summary = "Modificar particiones")
    public ResponseEntity<ApiResponseDTO<String>> modifyPartitions(@PathVariable String name, @RequestParam int total) {
        try { svc.modifyPartitions(name, total); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Particiones actualizadas", name, 1L)); }
        catch (Exception e) { return ResponseEntity.status(400).body(new ApiResponseDTO<>(false, 400, e.getMessage(), null, 0L)); }
    }

    @PutMapping("/topics/{name}/configs")
    @Operation(summary = "Modificar configuraciones del tópico")
    public ResponseEntity<ApiResponseDTO<String>> updateConfigs(@PathVariable String name, @RequestBody Map<String, String> configs) {
        try { svc.alterTopicConfig(name, configs); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Configs actualizadas", name, 1L)); }
        catch (Exception e) { return ResponseEntity.status(400).body(new ApiResponseDTO<>(false, 400, e.getMessage(), null, 0L)); }
    }

    @DeleteMapping("/topics/{name}")
    @Operation(summary = "Eliminar tópico")
    public ResponseEntity<ApiResponseDTO<String>> deleteTopic(@PathVariable String name) {
        try { svc.deleteTopic(name); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "Tópico eliminado", name, 1L)); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }

    @GetMapping("/consumer-groups")
    @Operation(summary = "Listar Consumer Groups")
    public ResponseEntity<ApiResponseDTO<List<Map<String, Object>>>> listConsumerGroups() {
        try { List<Map<String, Object>> g = svc.listConsumerGroups(); return ResponseEntity.ok(new ApiResponseDTO<>(true, 200, "OK", g, (long) g.size())); }
        catch (Exception e) { return ResponseEntity.status(500).body(new ApiResponseDTO<>(false, 500, e.getMessage(), null, 0L)); }
    }
}
