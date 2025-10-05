package com.jk.api_governance_service.services;

import com.jk.api_governance_service.model.ApiContract;
import com.jk.api_governance_service.repository.ApiContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final ApiContractRepository repo;

    public ApiContract fetchAndStoreContract(String serviceName, String apiUrl, String version) {
        WebClient client = WebClient.create();
        String openApiJson = client.get()
                .uri(apiUrl)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        ApiContract contract = ApiContract.builder()
                .serviceName(serviceName)
                .apiUrl(apiUrl)
                .version(version)
                .openApiSpec(openApiJson)
                .fetchedAt(LocalDateTime.now())
                .build();

        return repo.save(contract);
    }
}
