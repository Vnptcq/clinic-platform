package com.hustle.clinic.modules.insurance.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Insurance Claim Item Entity - Phase 5.3 Insurance Core
 * 
 * CRITICAL RULES:
 * 1. Maps each InvoiceItem to insurance coverage
 * 2. Only items with coverage are included
 * 3. coveredAmount is SNAPSHOT (immutable)
 * 4. coverageApplied stores which coverage rule was used
 * 
 * Relationships:
 * - N InsuranceClaimItems → 1 InsuranceClaim
 * - 1 InsuranceClaimItem → 1 InvoiceItem
 * - 1 InsuranceClaimItem → 1 ServiceCatalog
 */
@Entity
@Table(name = "insurance_claim_items")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceClaimItem extends BaseEntity {

    /**
     * Insurance Claim ID
     */
    @Column(name = "claim_id", nullable = false)
    private UUID claimId;

    /**
     * Invoice Item ID - Link to invoice item being covered
     */
    @Column(name = "invoice_item_id", nullable = false)
    private UUID invoiceItemId;

    /**
     * Service Catalog ID - For coverage lookup
     * CRITICAL: Must match InvoiceItem.serviceCatalogId
     */
    @Column(name = "service_catalog_id", nullable = false)
    private UUID serviceCatalogId;

    /**
     * Covered Amount - Amount insurance will pay for this item
     * SNAPSHOT - calculated from InsuranceCoverage.calculateCoveredAmount()
     * IMMUTABLE
     */
    @Column(name = "covered_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal coveredAmount;

    /**
     * Coverage Applied - Description of coverage rule used
     * Example: "80% coverage, max 1,000,000"
     * For audit and transparency
     */
    @Column(name = "coverage_applied", length = 200)
    private String coverageApplied;

    /**
     * Check if item is fully covered (covered_amount = item amount)
     */
    public boolean isFullyCovered(BigDecimal itemAmount) {
        return coveredAmount.compareTo(itemAmount) == 0;
    }

    /**
     * Check if item is partially covered
     */
    public boolean isPartiallyCovered(BigDecimal itemAmount) {
        return coveredAmount.compareTo(BigDecimal.ZERO) > 0 
            && coveredAmount.compareTo(itemAmount) < 0;
    }
}
