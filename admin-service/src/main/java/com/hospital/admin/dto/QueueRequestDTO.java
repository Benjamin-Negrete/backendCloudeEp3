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
public class QueueRequestDTO {

    private String name;
    private boolean durable;
    private boolean exclusive;
    private boolean autoDelete;
    private String deadLetterExchange;
    private String deadLetterRoutingKey;
    private Map<String, Object> arguments;
}
