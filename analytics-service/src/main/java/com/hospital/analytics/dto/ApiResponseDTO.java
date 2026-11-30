package com.hospital.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDTO<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean status;
    private int code;
    private String message;
    private T data;
    private Long count;
}
