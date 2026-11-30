package com.hospital.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientEventDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String rut;
    private String firstName;
    private String lastName;
    private String email;
    private String action;
    private LocalDateTime timestamp;
    private String source;
    private String traceId;
}
