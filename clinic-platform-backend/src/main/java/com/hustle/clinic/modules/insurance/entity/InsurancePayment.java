package com.hustle.clinic.modules.insurance.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.insurance.enums.InsurancePaymentStatus;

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
 * Insurance Payment Entity - Phase 5.3 Insurance Core
 * 
 * CRITICAL RULES:
 * 1. Only ONE InsurancePayment per claim
 * 2. Created only when claim is APPROVED
 * 3. Creates Payment(method=INSURANCE) via PaymentService
 * 4. IMMUTABLE after PAID
 * 
 * Integration:
 * InsuranceClaim(APPROVED) → InsurancePayment → Payment(INSURANCE) → Invoice
 * 
 * Relationships:
 * - 1 InsuranceClaim → 1 InsurancePayment
 * - 1 InsurancePayment → 1 Payment (via payment_id)
 */
@Entity
@Table(name = "insurance_payments")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsurancePayment extends BaseEntity {

    /**
     * Insurance Claim ID - ONE payment per claim (UNIQUE)
     */
    @Column(name = "claim_id", nullable = false, unique = true)
    private UUID claimId;

    /**
     * Invoice ID - For quick lookup
     */
    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;

    /**
     * Payment ID - Link to Payment entity (method = INSURANCE)
     * Created via PaymentService
     */
    @Column(name = "payment_id")
    private UUID paymentId;

    /**
     * Amount - Insurance payment amount (from claim.insuranceAmount)
     * SNAPSHOT - IMMUTABLE
     */
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    /**
     * Payment Status
     * PENDING → PAID | REJECTED
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InsurancePaymentStatus status;

    /**
     * Paid At - When payment was completed
     */
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    /**
     * Check if payment is IMMUTABLE
     */
    public boolean isImmutable() {
        return status.isFinal();
    }

    /**
     * Check if payment can be completed
     */
    public boolean canBePaid() {
        return status.isPending();
    }

    /**
     * Check if payment can be rejected
     */
    public boolean canBeRejected() {
        return status.isPending();
    }

    /**
     * Validate transition to target status
     */
    public boolean canTransitionTo(InsurancePaymentStatus targetStatus) {
        return status.canTransitionTo(targetStatus);
    }
}
