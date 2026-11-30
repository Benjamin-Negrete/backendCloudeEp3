package com.hospital.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicRequestDTO {

    private String topicName;
    private int partitions;
    private short replicationFactor;
    private Long retentionMs;
    private String cleanupPolicy;
    private Map<String, String> additionalConfigs;
}
