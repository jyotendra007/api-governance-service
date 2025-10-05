package com.jk.api_governance_service.services;

import org.openapitools.openapidiff.core.OpenApiCompare;
import org.openapitools.openapidiff.core.model.ChangedOpenApi;
import org.springframework.stereotype.Service;

@Service
public class DiffService {

    public String compareContracts(String oldSpec, String newSpec) {
        ChangedOpenApi diff = OpenApiCompare.fromContents(oldSpec, newSpec);
        if (diff.isUnchanged()) {
            return "No differences found";
        }
        return "Breaking changes: " + diff.getChangedOperations().size();
    }
}
