package com.jk.api_governance_service.controller;

import com.jk.api_governance_service.services.ApiValidationService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/api-validate")
public class ApiValidationController {

    private final ApiValidationService validator;

    public ApiValidationController(ApiValidationService validator) {
        this.validator = validator;
    }

    @GetMapping
    public Map<String, Object> validate(@RequestParam String specUrl) {
        return validator.validateApi(specUrl);
    }
}
