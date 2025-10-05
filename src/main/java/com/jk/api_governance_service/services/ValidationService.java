package com.jk.api_governance_service.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jk.api_governance_service.dto.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

//missing imports - find reason
import org.springframework.web.client.RestTemplate;

@Service
public class ValidationService {

    public List<String> validate(String openApiSpecJson) {
        List<String> violations = new ArrayList<>();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(openApiSpecJson);
            JsonNode paths = root.path("paths");

            for (Iterator<Map.Entry<String, JsonNode>> it = paths.fields(); it.hasNext();) {
                Map.Entry<String, JsonNode> path = it.next();
                for (Iterator<Map.Entry<String, JsonNode>> ops = path.getValue().fields(); ops.hasNext();) {
                    Map.Entry<String, JsonNode> op = ops.next();

                    JsonNode desc = op.getValue().path("description");
                    if (desc.isMissingNode() || desc.asText().isEmpty()) {
                        violations.add("Missing description for " + op.getKey().toUpperCase() + " " + path.getKey());
                    }
                }
            }
        } catch (Exception e) {
            violations.add("Invalid OpenAPI JSON: " + e.getMessage());
        }

        return violations;
    }


    //adding new methods
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ValidationResult validateSwagger(String serviceName, String serviceUrl) {
        ValidationResult result = new ValidationResult();
        result.setServiceName(serviceName);

        try {
            // 1️⃣ Fetch OpenAPI spec
            String swaggerJson = restTemplate.getForObject(serviceUrl + "/v3/api-docs", String.class);
            JsonNode root = objectMapper.readTree(swaggerJson);
            JsonNode paths = root.path("paths");

            List<String> violations = new ArrayList<>();

            for (Iterator<String> it = paths.fieldNames(); it.hasNext(); ) {
                String path = it.next();
                JsonNode pathNode = paths.get(path);

                for (Iterator<String> methods = pathNode.fieldNames(); methods.hasNext(); ) {
                    String method = methods.next();
                    JsonNode operation = pathNode.get(method);

                    // Rule 1️⃣: Every operation must have summary
                    if (operation.path("summary").isMissingNode() || operation.path("summary").asText().isEmpty()) {
                        violations.add(method.toUpperCase() + " " + path + " is missing a summary.");
                    }

                    // Rule 2️⃣: Each operation should have at least one response
                    if (operation.path("responses").isMissingNode() || operation.path("responses").size() == 0) {
                        violations.add(method.toUpperCase() + " " + path + " has no response documentation.");
                    }

                    // Rule 3️⃣: Must specify security (if applicable)
                    if (operation.path("security").isMissingNode() || operation.path("security").isEmpty()) {
                        violations.add(method.toUpperCase() + " " + path + " does not specify security requirements.");
                    }

                    // Rule 4️⃣: Path naming convention (plural, kebab-case)
                    if (!isPathNamingValid(path)) {
                        violations.add("Path naming convention violated: " + path);
                    }

                    // Rule 5️⃣: Deprecated endpoint check
                    if (operation.path("deprecated").asBoolean(false)) {
                        violations.add(method.toUpperCase() + " " + path + " is marked as deprecated.");
                    }
                }
            }

            result.setViolations(violations);
            result.setCompliant(violations.isEmpty());
            result.setMessage(violations.isEmpty() ? "All checks passed ✅" : "Validation failed ❌");

        } catch (Exception e) {
            result.setCompliant(false);
            result.setMessage("Error fetching or parsing OpenAPI spec: " + e.getMessage());
        }

        return result;
    }

//    private boolean isPathNamingValid(String path) {
//        // simple rule: plural + kebab-case (e.g., /products, /user-profiles)
//        return path.matches("^/[a-z0-9-]+(\\/[a-z0-9-]+)*$") && path.endsWith("s");
//    }

    private boolean isPathNamingValid(String path) {
        // allow path variables in curly braces and enforce plural + kebab-case
        return path.matches("^(/[a-z0-9-]+|/[a-z0-9-]+/\\{[a-zA-Z0-9_-]+})(/[a-z0-9-]+|/\\{[a-zA-Z0-9_-]+})*$")
                && path.contains("/")
                && path.replaceAll("\\{[a-zA-Z0-9_-]+}", "").matches(".*s(/.*)?$");
    }


    //till here new methods written
}
