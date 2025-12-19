package com.hustle.clinic.modules.insurance.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hustle.clinic.modules.insurance.entity.InsuranceSettlement;
import com.hustle.clinic.modules.insurance.enums.SettlementStatus;

/**
 * Repository for Insurance Settlement - Phase 5.4 Insurance Reconciliation
 */
public interface InsuranceSettlementRepository extends JpaRepository<InsuranceSettlement, UUID> {
    
    /**
     * Find settlement by ID and clinic ID (multi-tenant)
     */
    Optional<InsuranceSettlement> findByIdAndClinicId(UUID id, UUID clinicId);
    
    /**
     * Find settlement by insurance claim ID
     * CRITICAL: ONE settlement per claim (UNIQUE constraint)
     */
    Optional<InsuranceSettlement> findByInsuranceClaimId(UUID insuranceClaimId);
    
    /**
     * Check if settlement exists for claim
     */
    boolean existsByInsuranceClaimId(UUID insuranceClaimId);
    
    /**
     * Find all settlements for clinic
     */
    List<InsuranceSettlement> findByClinicId(UUID clinicId);
    
    /**
     * Find settlements by status
     */
    List<InsuranceSettlement> findByClinicIdAndStatus(UUID clinicId, SettlementStatus status);
    
    /**
     * Find all PENDING settlements for clinic (for aging report)
     */
    @Query("SELECT s FROM InsuranceSettlement s WHERE s.clinicId = :clinicId AND s.status = 'PENDING' AND s.deletedAt IS NULL ORDER BY s.createdAt ASC")
    List<InsuranceSettlement> findPendingByClinicId(@Param("clinicId") UUID clinicId);
}
