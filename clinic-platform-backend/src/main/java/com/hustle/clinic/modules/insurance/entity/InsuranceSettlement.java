package com.hustle.clinic.modules.insurance.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.insurance.enums.SettlementStatus;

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
 * Insurance Settlement Entity - Phase 5.4 Insurance Reconciliation
 * 
 * CRITICAL PURPOSE:
 * - Track ACTUAL money received from insurance vs APPROVED claim amount
 * - Support multi-payment reconciliation (BHYT may pay in installments)
 * - Provide audit trail for accounting
 * 
 * IMMUTABILITY RULE:
 * - Once status is MATCHED, SHORT_PAID, or OVER_PAID → IMMUTABLE
 * - reconciledAt and reconciledBy are SET ONCE
 * 
 * ABSOLUTE PROHIBITIONS:
 * - ❌ NEVER auto-adjust Invoice.total
 * - ❌ NEVER auto-adjust InsuranceClaim.insuranceAmount
 * - ❌ NEVER call PaymentService from settlement logic
 * - ❌ NEVER change Invoice status
 * 
 * Relationships:
 * - 1 InsuranceSettlement → 1 InsuranceClaim (UNIQUE)
 * - 1 InsuranceSettlement → N InsuranceSettlementTransaction
 */
@Entity
@Table(name = "insurance_settlements")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceSettlement extends AuditableEntity {
    
    /**
     * Clinic ID - Multi-tenant scoping
     */
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;
    
    /**
     * Insurance Claim ID - ONE settlement per claim (UNIQUE)
     */
    @Column(name = "insurance_claim_id", nullable = false, unique = true)
    private UUID insuranceClaimId;
    
    /**
     * Expected Amount - From InsuranceClaim.insuranceAmount
     * SNAPSHOT: Set at creation, NEVER modified
     */
    @Column(name = "expected_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal expectedAmount;
    
    /**
     * Received Amount - SUM of all transactions
     * Updated as transactions are recorded
     */
    @Column(name = "received_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal receivedAmount = BigDecimal.ZERO;
    
    /**
     * Difference Amount - receivedAmount - expectedAmount
     * - Positive: OVER_PAID
     * - Zero: MATCHED
     * - Negative: SHORT_PAID
     */
    @Column(name = "difference_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal differenceAmount = BigDecimal.ZERO;
    
    /**
     * Settlement Status
     * - PENDING: Waiting for money
     * - MATCHED: Received exactly expected
     * - SHORT_PAID: Received less (patient owes)
     * - OVER_PAID: Received more (credit)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SettlementStatus status = SettlementStatus.PENDING;
    
    /**
     * Reconciled At - When settlement was finalized
     * NULL if status = PENDING
     * SET ONCE when status changes from PENDING
     */
    @Column(name = "reconciled_at")
    private Instant reconciledAt;
    
    /**
     * Reconciled By - Staff who reconciled the settlement
     * NULL if status = PENDING
     * SET ONCE when status changes from PENDING
     */
    @Column(name = "reconciled_by")
    private UUID reconciledBy;
    
    /**
     * Check if settlement is reconciled (final state)
     * @return true if status is not PENDING
     */
    public boolean isReconciled() {
        return status.isReconciled();
    }
    
    /**
     * Check if settlement can accept new transactions
     * @return true if status is PENDING
     */
    public boolean canAcceptTransaction() {
        return status.canAcceptTransaction();
    }
    
    /**
     * Calculate and update difference amount
     * differenceAmount = receivedAmount - expectedAmount
     */
    public void updateDifference() {
        if (expectedAmount != null && receivedAmount != null) {
            this.differenceAmount = receivedAmount.subtract(expectedAmount);
        }
    }
    
    /**
     * Determine settlement status based on difference
     * - difference == 0 → MATCHED
     * - difference < 0 → SHORT_PAID
     * - difference > 0 → OVER_PAID
     * 
     * @return SettlementStatus based on current difference
     */
    public SettlementStatus determineStatus() {
        if (differenceAmount == null || differenceAmount.compareTo(BigDecimal.ZERO) == 0) {
            return SettlementStatus.MATCHED;
        } else if (differenceAmount.compareTo(BigDecimal.ZERO) < 0) {
            return SettlementStatus.SHORT_PAID;
        } else {
            return SettlementStatus.OVER_PAID;
        }
    }
}
