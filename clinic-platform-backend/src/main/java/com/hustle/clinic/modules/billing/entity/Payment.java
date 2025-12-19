package com.hustle.clinic.modules.billing.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.billing.enums.PaymentMethod;
import com.hustle.clinic.modules.billing.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Payment Entity - Phase 5.2 Payment Core
 * 
 * CRITICAL RULES:
 * 1. Strict workflow: PENDING → COMPLETED | FAILED | CANCELLED
 * 2. Only COMPLETED payments affect invoice balance
 * 3. COMPLETED payments are FINANCIALLY IMMUTABLE
 * 4. Multiple payments per invoice allowed (partial payments)
 * 5. Payment amount is SNAPSHOT (never recalculated)
 * 6. No transitions from final states (COMPLETED/FAILED/CANCELLED)
 * 
 * Accounting Rules:
 * - Invoice total is SOURCE OF TRUTH
 * - Payments are NEVER deleted (only FAILED/CANCELLED)
 * - Sum of COMPLETED payments determines invoice status
 * - Overpayment is STRICTLY FORBIDDEN
 */
@Entity
@Table(name = "payments")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends BaseEntity {

    /**
     * Clinic ID - Multi-tenant scoping (REQUIRED)
     */
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    /**
     * Invoice ID - Payment for which invoice
     * Multiple payments can exist for one invoice (partial payments)
     */
    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;

    /**
     * Payment Reference - Unique identifier for tracking
     * Format: PAY-{YYYYMMDD}-{sequence}
     * Example: PAY-20251219-00001
     * Generated automatically
     */
    @Column(name = "payment_reference", unique = true, nullable = false, length = 50)
    private String paymentReference;

    /**
     * Payment Method - How payment was made
     * CASH | BANK_TRANSFER | POS | E_WALLET | INSURANCE
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 20)
    private PaymentMethod method;

    /**
     * Payment Status - Current state
     * PENDING → COMPLETED | FAILED | CANCELLED
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentStatus status;

    /**
     * Amount - Payment amount (SNAPSHOT)
     * CRITICAL: This is the actual amount paid, NOT calculated
     * Must be > 0 and <= remaining invoice balance
     */
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    /**
     * Paid At - When payment was successfully completed
     * NULL for PENDING payments
     * Set when status transitions to COMPLETED
     */
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    /**
     * Received By - UUID of user who received the payment
     * Cashier or billing staff
     */
    @Column(name = "received_by", nullable = false)
    private UUID receivedBy;

    /**
     * Failure Reason - Why payment failed
     * Required when status = FAILED
     */
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    /**
     * Notes - Additional information
     * Transaction ID, reference number, etc.
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Created At - Audit field
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Updated At - Audit field
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Pre-persist hook
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = PaymentStatus.PENDING;
        }
    }

    /**
     * Pre-update hook
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Check if payment is in final state (no further transitions allowed)
     * COMPLETED | FAILED | CANCELLED are final states
     */
    public boolean isFinal() {
        return status != null && status.isFinal();
    }

    /**
     * Check if payment is successful and affects invoice balance
     * Only COMPLETED payments are counted in invoice totals
     */
    public boolean isSuccessful() {
        return status == PaymentStatus.COMPLETED;
    }

    /**
     * Check if payment affects invoice balance calculation
     * Only COMPLETED payments contribute to paid amount
     * 
     * CRITICAL: This is the ONLY way to determine if payment counts
     */
    public boolean isAffectingInvoice() {
        return status != null && status.isAffectingInvoice();
    }

    /**
     * Check if payment is pending
     */
    public boolean isPending() {
        return status == PaymentStatus.PENDING;
    }

    /**
     * Check if payment is completed
     */
    public boolean isCompleted() {
        return status == PaymentStatus.COMPLETED;
    }

    /**
     * Check if payment is failed
     */
    public boolean isFailed() {
        return status == PaymentStatus.FAILED;
    }

    /**
     * Check if payment is cancelled
     */
    public boolean isCancelled() {
        return status == PaymentStatus.CANCELLED;
    }

    /**
     * Validate if status transition is allowed
     * 
     * Valid transitions:
     * - PENDING → COMPLETED
     * - PENDING → FAILED
     * - PENDING → CANCELLED
     * - No transitions from final states
     */
    public boolean canTransitionTo(PaymentStatus newStatus) {
        return status != null && status.canTransitionTo(newStatus);
    }

    /**
     * Check if payment is IMMUTABLE
     * COMPLETED payments are financially immutable
     */
    public boolean isImmutable() {
        return status == PaymentStatus.COMPLETED;
    }
}
