package com.jk.api_governance_service.repository;

import com.jk.api_governance_service.model.ApiContract;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApiContractRepository extends JpaRepository<ApiContract, Long> {
    List<ApiContract> findByServiceNameOrderByFetchedAtDesc(String serviceName);
}
