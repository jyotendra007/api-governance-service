package com.jk.api_governance_service.controller;

import com.jk.api_governance_service.dto.ValidationRequest;
import com.jk.api_governance_service.dto.ValidationResult;
import com.jk.api_governance_service.services.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/validate")
public class ValidationController {

    @Autowired
    private ValidationService validationService;

    // 🔹 Call this endpoint to validate a given microservice
    @PostMapping
    public ValidationResult validateService(@RequestBody ValidationRequest request) {
        return validationService.validateSwagger(request.getServiceName(), request.getServiceUrl());
    }
}
