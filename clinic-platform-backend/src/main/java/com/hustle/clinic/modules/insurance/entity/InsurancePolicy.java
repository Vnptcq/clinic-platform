package com.hustle.clinic.modules.insurance.entity;

import java.time.LocalDate;
import java.util.UUID;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.insurance.enums.InsurancePolicyStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Insurance Policy Entity - Phase 5.3 Insurance Core
 * 
 * CRITICAL RULES:
 * 1. Only ACTIVE policies within validity period can be used for claims
 * 2. One patient can have multiple policies (only ONE can be ACTIVE)
 * 3. Policy linked to ServiceCatalog via InsuranceCoverage
 * 
 * Relationships:
 * - 1 Patient → N InsurancePolicies
 * - 1 InsurancePolicy → N InsuranceCoverages
 * - 1 InsurancePolicy → N InsuranceClaims
 */
@Entity
@Table(name = "insurance_policies")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsurancePolicy extends AuditableEntity {

    /**
     * Clinic ID - Multi-tenant scoping
     */
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    /**
     * Insurance Provider Name
     * Example: "Bảo Hiểm Xã Hội", "Bảo Việt", "Prudential"
     */
    @Column(name = "provider_name", nullable = false, length = 200)
    private String providerName;

    /**
     * Policy Number - Unique identifier from insurance company
     * Example: BHYT card number, insurance policy number
     */
    @Column(name = "policy_number", nullable = false, length = 100)
    private String policyNumber;

    /**
     * Patient ID - Policy holder
     */
    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    /**
     * Valid From Date - Policy start date
     */
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    /**
     * Valid To Date - Policy end date
     */
    @Column(name = "valid_to", nullable = false)
    private LocalDate validTo;

    /**
     * Policy Status
     * ACTIVE: Can be used for claims
     * SUSPENDED: Temporarily disabled
     * EXPIRED: Past valid_to date
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InsurancePolicyStatus status;

    /**
     * Check if policy is active and within validity period
     * CRITICAL: Used for claim validation
     */
    public boolean isActiveAndValid(LocalDate checkDate) {
        if (status != InsurancePolicyStatus.ACTIVE) {
            return false;
        }

        return !checkDate.isBefore(validFrom) && !checkDate.isAfter(validTo);
    }

    /**
     * Check if policy is active and valid today
     */
    public boolean isActiveAndValidToday() {
        return isActiveAndValid(LocalDate.now());
    }

    /**
     * Check if policy has expired (past valid_to date)
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(validTo);
    }

    /**
     * Check if policy can be used for claims
     */
    public boolean canBeUsedForClaim() {
        return status.canBeUsedForClaim() && isActiveAndValidToday();
    }
}
