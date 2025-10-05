package com.jk.api_governance_service.controller;

import com.jk.api_governance_service.dto.ValidationResult;
import com.jk.api_governance_service.model.ApiContract;
import com.jk.api_governance_service.repository.ApiContractRepository;
import com.jk.api_governance_service.services.ContractService;
import com.jk.api_governance_service.services.DiffService;
import com.jk.api_governance_service.services.GovernanceService;
import com.jk.api_governance_service.services.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contracts")
@RequiredArgsConstructor
public class GovernanceController {

    private final ContractService contractService;
    private final ApiContractRepository repo;
    private final ValidationService validationService;
    private final DiffService diffService;
    private final GovernanceService governanceService;

    @PostMapping("/register")
    public ApiContract registerService(
            @RequestParam String serviceName,
            @RequestParam String version,
            @RequestParam String apiUrl
    ) {
        return contractService.fetchAndStoreContract(serviceName, apiUrl, version);
    }

    @PostMapping("/validate")
    public List<String> validateService(
            @RequestParam String serviceName,
            @RequestParam String version
    ) {
        ApiContract latest = repo.findByServiceNameOrderByFetchedAtDesc(serviceName)
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Contract not found"));
        return validationService.validate(latest.getOpenApiSpec());
    }


    @PostMapping("/compare")
    public String compareContracts(
            @RequestParam String serviceName
    ) {
        List<ApiContract> versions = repo.findByServiceNameOrderByFetchedAtDesc(serviceName);
        if (versions.size() < 2) {
            return "Not enough versions to compare.";
        }
        String oldSpec = versions.get(1).getOpenApiSpec();
        String newSpec = versions.get(0).getOpenApiSpec();
        return diffService.compareContracts(oldSpec, newSpec);
    }

    @PostMapping("/full-validate")
    public ValidationResult fullValidate(
            @RequestParam String serviceName,
            @RequestParam String version,
            @RequestParam String apiUrl
    ) {
        return governanceService.runFullValidation(serviceName, version, apiUrl);
    }


}
