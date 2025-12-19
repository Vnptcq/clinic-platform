package com.hustle.clinic.modules.insurance.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.insurance.enums.InsuranceCoverageType;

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
 * Insurance Coverage Entity - Phase 5.3 Insurance Core
 * 
 * CRITICAL RULES:
 * 1. Coverage is linked to ServiceCatalog (NOT MedicalService)
 * 2. Coverage can be PERCENTAGE or FIXED_AMOUNT
 * 3. max_amount_per_service applies as ceiling
 * 4. Coverage CANNOT be modified after claim is created
 * 
 * Relationships:
 * - N InsuranceCoverages → 1 InsurancePolicy
 * - N InsuranceCoverages → 1 ServiceCatalog
 */
@Entity
@Table(name = "insurance_coverages")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceCoverage extends BaseEntity {

    /**
     * Insurance Policy ID
     */
    @Column(name = "policy_id", nullable = false)
    private UUID policyId;

    /**
     * Service Catalog ID - Which service is covered
     * CRITICAL: Coverage is based on ServiceCatalog, not MedicalService
     */
    @Column(name = "service_catalog_id", nullable = false)
    private UUID serviceCatalogId;

    /**
     * Coverage Type
     * PERCENTAGE: coverage_value is % (0-100)
     * FIXED_AMOUNT: coverage_value is fixed amount
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "coverage_type", nullable = false, length = 20)
    private InsuranceCoverageType coverageType;

    /**
     * Coverage Value
     * - For PERCENTAGE: value 0-100 (80 = 80%)
     * - For FIXED_AMOUNT: absolute amount (50000 = 50,000 VND)
     */
    @Column(name = "coverage_value", nullable = false, precision = 18, scale = 2)
    private BigDecimal coverageValue;

    /**
     * Max Amount Per Service - Coverage ceiling
     * NULL = no limit
     * 
     * Example: 80% coverage with max 1,000,000
     * - Service 500,000 → 80% = 400,000 (under max, OK)
     * - Service 2,000,000 → 80% = 1,600,000 → capped at 1,000,000
     */
    @Column(name = "max_amount_per_service", precision = 18, scale = 2)
    private BigDecimal maxAmountPerService;

    /**
     * Calculate covered amount for given service price
     * 
     * CRITICAL calculation logic:
     * 1. Apply coverage based on type
     * 2. Apply max limit if set
     * 3. Never exceed service price
     * 
     * @param servicePrice - Price from InvoiceItem (snapshot)
     * @return Covered amount
     */
    public BigDecimal calculateCoveredAmount(BigDecimal servicePrice) {
        if (servicePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal coveredAmount;

        if (coverageType == InsuranceCoverageType.PERCENTAGE) {
            // Percentage-based: price * (percentage / 100)
            coveredAmount = servicePrice
                .multiply(coverageValue)
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
        } else {
            // Fixed amount: use coverage_value as-is
            coveredAmount = coverageValue;
        }

        // Apply max limit if set
        if (maxAmountPerService != null && coveredAmount.compareTo(maxAmountPerService) > 0) {
            coveredAmount = maxAmountPerService;
        }

        // Never exceed service price (insurance can't pay more than service costs)
        if (coveredAmount.compareTo(servicePrice) > 0) {
            coveredAmount = servicePrice;
        }

        return coveredAmount;
    }

    /**
     * Check if this coverage applies to service
     */
    public boolean appliesToService(UUID serviceCatalogId) {
        return this.serviceCatalogId.equals(serviceCatalogId);
    }
}
