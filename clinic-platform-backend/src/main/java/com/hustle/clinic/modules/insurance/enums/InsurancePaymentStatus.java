package com.hustle.clinic.modules.insurance.enums;

/**
 * Insurance Payment Status - Phase 5.3 Insurance Core
 * 
 * Status for InsurancePayment entity
 * Links to Payment entity (method = INSURANCE)
 * 
 * Workflow:
 * PENDING → PAID | REJECTED
 */
public enum InsurancePaymentStatus {
    /**
     * Payment created but not yet processed
     * Waiting for insurance company to pay
     */
    PENDING,

    /**
     * Payment completed
     * Payment(method=INSURANCE) created and completed
     * IMMUTABLE
     */
    PAID,

    /**
     * Payment rejected by insurance company
     * IMMUTABLE
     */
    REJECTED;

    /**
     * Check if payment is pending
     */
    public boolean isPending() {
        return this == PENDING;
    }

    /**
     * Check if payment is completed
     */
    public boolean isPaid() {
        return this == PAID;
    }

    /**
     * Check if payment is rejected
     */
    public boolean isRejected() {
        return this == REJECTED;
    }

    /**
     * Check if payment is in FINAL state (IMMUTABLE)
     */
    public boolean isFinal() {
        return this == PAID || this == REJECTED;
    }

    /**
     * Check if payment can transition to target status
     */
    public boolean canTransitionTo(InsurancePaymentStatus target) {
        return switch (this) {
            case PENDING -> target == PAID || target == REJECTED;
            case PAID, REJECTED -> false; // Terminal states
        };
    }
}
