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
public class TopicResponseDTO {

    private String topicName;
    private int partitions;
    private int replicationFactor;
    private Map<String, String> configs;
    private boolean isInternal;
}
