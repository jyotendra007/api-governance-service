package com.jk.api_governance_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {
    private String serviceName;
    private String version;
    private boolean isCompliant;
    private List<String> violations;
    private String driftSummary;
    private String message;
}

