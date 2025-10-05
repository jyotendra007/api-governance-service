package com.jk.api_governance_service.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ApiValidationService {

    private final ObjectMapper mapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    // Rules can be later loaded from YAML dynamically
    private final Map<String, List<String>> expectedResponses = Map.of(
            "get-by-id", List.of("200", "404"),
            "get-all", List.of("200"),
            "post", List.of("201", "400"),
            "put", List.of("200", "404"),
            "delete", List.of("204", "404")
    );

    public Map<String, Object> validateApi(String openApiUrl) {
        Map<String, Object> result = new HashMap<>();
        List<String> violations = new ArrayList<>();

        try {
            String json = restTemplate.getForObject(openApiUrl, String.class);
            JsonNode root = mapper.readTree(json);
            JsonNode paths = root.path("paths");

            // Iterate over all API paths
            paths.fieldNames().forEachRemaining(path -> {
                JsonNode pathItem = paths.path(path);
                pathItem.fieldNames().forEachRemaining(method -> {
                    JsonNode operation = pathItem.path(method);

                    String opType = inferOperationType(method, path);
                    List<String> expectedCodes = expectedResponses.getOrDefault(opType, List.of());

                    // Extract actual response codes
                    JsonNode responses = operation.path("responses");
                    List<String> actualCodes = new ArrayList<>();
                    responses.fieldNames().forEachRemaining(actualCodes::add);

                    // Compare expected vs actual
                    for (String expected : expectedCodes) {
                        if (!actualCodes.contains(expected)) {
                            violations.add(String.format(
                                    "%s %s missing expected response: %s",
                                    method.toUpperCase(), path, expected
                            ));
                        }
                    }
                });
            });

            result.put("isCompliant", violations.isEmpty());
            result.put("violations", violations);

        } catch (Exception e) {
            result.put("error", "Failed to fetch or parse OpenAPI spec: " + e.getMessage());
        }

        return result;
    }

    private String inferOperationType(String method, String path) {
        method = method.toLowerCase();
        if (method.equals("get") && path.matches(".*/\\{[^}]+}.*")) return "get-by-id";
        if (method.equals("get")) return "get-all";
        if (method.equals("post")) return "post";
        if (method.equals("put")) return "put";
        if (method.equals("delete")) return "delete";
        return "unknown";
    }
}
