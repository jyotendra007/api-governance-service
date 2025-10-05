package com.jk.api_governance_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiContract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String serviceName;
    private String version;
    private String apiUrl;

    @Column(columnDefinition = "TEXT")
    private String openApiSpec; // Store JSON content as text

    private LocalDateTime fetchedAt;
}
