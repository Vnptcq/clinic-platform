package com.hustle.clinic.modules.insurance.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hustle.clinic.modules.insurance.entity.InsuranceClaim;
import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;

public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, UUID> {
    
    Optional<InsuranceClaim> findByIdAndClinicId(UUID id, UUID clinicId);
    
    /**
     * CRITICAL: Check if invoice already has a claim (ONE per invoice)
     */
    Optional<InsuranceClaim> findByInvoiceId(UUID invoiceId);
    
    /**
     * CRITICAL: UNIQUE constraint validation
     */
    boolean existsByInvoiceId(UUID invoiceId);
    
    List<InsuranceClaim> findByPolicyId(UUID policyId);
    
    List<InsuranceClaim> findByClinicIdAndStatus(Long clinicId, InsuranceClaimStatus status);
}
