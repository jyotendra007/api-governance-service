package com.jk.api_governance_service.dto;

public class ValidationRequest {
    private String serviceName;
    private String serviceUrl; // base URL like http://localhost:8081

    // getters and setters
    public String getServiceName() {
        return serviceName;
    }
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }
    public String getServiceUrl() {
        return serviceUrl;
    }
    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }
}
