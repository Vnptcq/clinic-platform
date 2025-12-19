package com.hustle.clinic.modules.insurance.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hustle.clinic.modules.insurance.entity.InsuranceCoverage;

public interface InsuranceCoverageRepository extends JpaRepository<InsuranceCoverage, UUID> {
    
    List<InsuranceCoverage> findByPolicyId(UUID policyId);
    
    /**
     * CRITICAL: Find coverage for service during claim creation
     */
    Optional<InsuranceCoverage> findByPolicyIdAndServiceCatalogId(UUID policyId, UUID serviceCatalogId);
    
    /**
     * Bulk lookup for multiple policies
     */
    List<InsuranceCoverage> findAllByPolicyIdIn(List<Long> policyIds);
}
