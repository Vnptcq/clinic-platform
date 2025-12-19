package com.hustle.clinic.modules.billing.enums;

/**
 * Payment Status - Strict Workflow
 * 
 * PENDING → COMPLETED | FAILED | CANCELLED
 * 
 * Status Rules:
 * - PENDING: Payment initiated, not yet confirmed
 * - COMPLETED: Payment successful, affects invoice balance (IMMUTABLE)
 * - FAILED: Payment failed, does NOT affect invoice balance
 * - CANCELLED: Payment cancelled, does NOT affect invoice balance
 * 
 * CRITICAL:
 * - Only COMPLETED payments affect invoice totals
 * - COMPLETED payments are FINANCIALLY IMMUTABLE
 * - No transitions from final states (COMPLETED/FAILED/CANCELLED)
 */
public enum PaymentStatus {
    /**
     * PENDING: Payment initiated but not confirmed
     * - Can transition to COMPLETED, FAILED, or CANCELLED
     * - Does NOT affect invoice balance yet
     */
    PENDING,

    /**
     * COMPLETED: Payment successfully processed
     * - ✅ Affects invoice balance
     * - ✅ IMMUTABLE - cannot be changed or cancelled
     * - ✅ Final state
     * - Updates invoice status if fully paid
     */
    COMPLETED,

    /**
     * FAILED: Payment processing failed
     * - ❌ Does NOT affect invoice balance
     * - Final state
     * - Requires failure_reason
     */
    FAILED,

    /**
     * CANCELLED: Payment was cancelled
     * - ❌ Does NOT affect invoice balance
     * - Final state
     * - Requires cancellation reason
     */
    CANCELLED;

    /**
     * Check if payment is in final state (no further transitions allowed)
     */
    public boolean isFinal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }

    /**
     * Check if payment is successful and affects invoice balance
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }

    /**
     * Check if payment affects invoice balance calculation
     * Only COMPLETED payments are counted
     */
    public boolean isAffectingInvoice() {
        return this == COMPLETED;
    }

    /**
     * Check if payment can be completed
     */
    public boolean canComplete() {
        return this == PENDING;
    }

    /**
     * Check if payment can be failed
     */
    public boolean canFail() {
        return this == PENDING;
    }

    /**
     * Check if payment can be cancelled
     */
    public boolean canCancel() {
        return this == PENDING;
    }

    /**
     * Validate state transition
     */
    public boolean canTransitionTo(PaymentStatus newStatus) {
        return switch (this) {
            case PENDING -> newStatus == COMPLETED || newStatus == FAILED || newStatus == CANCELLED;
            case COMPLETED, FAILED, CANCELLED -> false; // Final states - no transitions
        };
    }
}
