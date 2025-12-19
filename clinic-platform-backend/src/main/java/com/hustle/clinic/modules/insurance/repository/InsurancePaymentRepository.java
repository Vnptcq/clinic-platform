package com.hustle.clinic.modules.insurance.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hustle.clinic.modules.insurance.entity.InsurancePayment;

public interface InsurancePaymentRepository extends JpaRepository<InsurancePayment, UUID> {
    
    /**
     * ONE payment per claim
     */
    Optional<InsurancePayment> findByClaimId(UUID claimId);
    
    /**
     * Check if payment already created for claim
     */
    boolean existsByClaimId(UUID claimId);
    
    Optional<InsurancePayment> findByInvoiceId(UUID invoiceId);
}
