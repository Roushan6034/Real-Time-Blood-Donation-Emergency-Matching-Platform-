package com.bloodmatch.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class ErrorResponse {
    private int status;
    private String message;
    private Map<String, String> validationErrors;
    
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
