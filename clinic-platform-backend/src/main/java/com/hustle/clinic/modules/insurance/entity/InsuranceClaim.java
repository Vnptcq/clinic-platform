package com.hustle.clinic.modules.insurance.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;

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
 * Insurance Claim Entity - Phase 5.3 Insurance Core
 * 
 * CRITICAL RULES:
 * 1. ONE claim per invoice (UNIQUE constraint on invoice_id)
 * 2. All amounts are SNAPSHOTS (immutable)
 * 3. IMMUTABLE after APPROVED
 * 4. Formula: total_invoice_amount = insurance_amount + patient_pay_amount
 * 5. Invoice.total NEVER changes (insurance is just payment source)
 * 
 * Workflow:
 * DRAFT → SUBMITTED → APPROVED | REJECTED
 *                   ↓
 *                 PAID (via InsurancePayment)
 * 
 * Relationships:
 * - 1 Invoice → 1 InsuranceClaim
 * - 1 InsurancePolicy → N InsuranceClaims
 * - 1 InsuranceClaim → N InsuranceClaimItems
 * - 1 InsuranceClaim → 1 InsurancePayment (when APPROVED)
 */
@Entity
@Table(name = "insurance_claims")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceClaim extends AuditableEntity {

    /**
     * Clinic ID - Multi-tenant scoping
     */
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    /**
     * Invoice ID - ONE claim per invoice (UNIQUE)
     */
    @Column(name = "invoice_id", nullable = false, unique = true)
    private UUID invoiceId;

    /**
     * Insurance Policy ID - Which policy covers this claim
     */
    @Column(name = "policy_id", nullable = false)
    private UUID policyId;

    /**
     * Claim Status
     * DRAFT → SUBMITTED → APPROVED | REJECTED → PAID
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InsuranceClaimStatus status;

    /**
     * Total Invoice Amount - SNAPSHOT from Invoice.totalAmount
     * SOURCE OF TRUTH for claim calculation
     * IMMUTABLE
     */
    @Column(name = "total_invoice_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalInvoiceAmount;

    /**
     * Insurance Amount - Amount insurance will pay
     * Calculated from InsuranceClaimItems
     * SUM(InsuranceClaimItem.coveredAmount)
     * SNAPSHOT - set when claim is created, IMMUTABLE
     */
    @Column(name = "insurance_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal insuranceAmount;

    /**
     * Patient Pay Amount - Amount patient must pay
     * Formula: patient_pay_amount = total_invoice_amount - insurance_amount
     * SNAPSHOT - IMMUTABLE
     */
    @Column(name = "patient_pay_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal patientPayAmount;

    /**
     * Submitted At - When claim was submitted for review
     */
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    /**
     * Approved At - When claim was approved
     */
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    /**
     * Approved By - Staff who approved the claim
     */
    @Column(name = "approved_by")
    private UUID approvedBy;

    /**
     * Rejected Reason - Why claim was rejected (REQUIRED if status = REJECTED)
     */
    @Column(name = "rejected_reason", length = 500)
    private String rejectedReason;

    /**
     * Check if claim is IMMUTABLE (cannot be modified)
     * Claims are immutable after APPROVED, REJECTED, or PAID
     */
    public boolean isImmutable() {
        return status.isFinal();
    }

    /**
     * Check if claim can be submitted
     */
    public boolean canBeSubmitted() {
        return status.isDraft();
    }

    /**
     * Check if claim can be approved
     */
    public boolean canBeApproved() {
        return status.isSubmitted();
    }

    /**
     * Check if claim can be rejected
     */
    public boolean canBeRejected() {
        return status.isSubmitted();
    }

    /**
     * Check if claim can be paid
     */
    public boolean canBePaid() {
        return status.canBePaid();
    }

    /**
     * Check if amounts are balanced
     * CRITICAL: total = insurance + patient_pay
     */
    public boolean isBalanced() {
        BigDecimal calculatedTotal = insuranceAmount.add(patientPayAmount);
        return calculatedTotal.compareTo(totalInvoiceAmount) == 0;
    }

    /**
     * Validate claim transition to target status
     */
    public boolean canTransitionTo(InsuranceClaimStatus targetStatus) {
        return status.canTransitionTo(targetStatus);
    }
}
