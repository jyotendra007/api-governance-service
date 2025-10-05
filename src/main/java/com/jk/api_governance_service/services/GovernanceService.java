package com.jk.api_governance_service.services;

import com.jk.api_governance_service.dto.ValidationResult;
import com.jk.api_governance_service.model.ApiContract;
import com.jk.api_governance_service.repository.ApiContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GovernanceService {

    private final ContractService contractService;
    private final ValidationService validationService;
    private final DiffService diffService;
    private final ApiContractRepository repo;

    public ValidationResult runFullValidation(String serviceName, String version, String apiUrl) {
        // 1️⃣ Fetch and store the latest OpenAPI contract
        ApiContract latest = contractService.fetchAndStoreContract(serviceName, apiUrl, version);

        // 2️⃣ Governance validation
        List<String> violations = validationService.validate(latest.getOpenApiSpec());
        boolean isCompliant = violations.isEmpty();

        // 3️⃣ Drift detection
        List<ApiContract> allVersions = repo.findByServiceNameOrderByFetchedAtDesc(serviceName);
        String driftSummary = "No previous version found.";
        if (allVersions.size() >= 2) {
            String oldSpec = allVersions.get(1).getOpenApiSpec();
            String newSpec = allVersions.get(0).getOpenApiSpec();
            driftSummary = diffService.compareContracts(oldSpec, newSpec);
        }

        // 4️⃣ Combine results
        return ValidationResult.builder()
                .serviceName(serviceName)
                .version(version)
                .isCompliant(isCompliant)
                .violations(violations)
                .driftSummary(driftSummary)
                .message(isCompliant ? "Validation passed ✅" : "Validation failed ❌")
                .build();
    }
}
