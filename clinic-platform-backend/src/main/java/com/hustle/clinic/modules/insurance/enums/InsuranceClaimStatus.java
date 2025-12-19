package com.hustle.clinic.modules.insurance.enums;

/**
 * Insurance Claim Status - Phase 5.3 Insurance Core
 * 
 * CRITICAL: Workflow is IMMUTABLE after APPROVED
 * 
 * Workflow:
 * DRAFT → SUBMITTED → APPROVED | REJECTED
 *                   ↓
 *                 PAID (via InsurancePayment)
 */
public enum InsuranceClaimStatus {
    /**
     * Claim created but not yet submitted
     * Can be modified or deleted
     */
    DRAFT,

    /**
     * Claim submitted for review
     * Waiting for approval/rejection
     */
    SUBMITTED,

    /**
     * Claim approved
     * IMMUTABLE - cannot be modified
     * Ready for payment
     */
    APPROVED,

    /**
     * Claim rejected
     * IMMUTABLE - cannot be modified
     * Requires rejected_reason
     */
    REJECTED,

    /**
     * Claim paid
     * InsurancePayment created and completed
     */
    PAID;

    /**
     * Check if claim is in draft state (can be modified)
     */
    public boolean isDraft() {
        return this == DRAFT;
    }

    /**
     * Check if claim is submitted (awaiting review)
     */
    public boolean isSubmitted() {
        return this == SUBMITTED;
    }

    /**
     * Check if claim is approved (ready for payment)
     */
    public boolean isApproved() {
        return this == APPROVED;
    }

    /**
     * Check if claim is rejected
     */
    public boolean isRejected() {
        return this == REJECTED;
    }

    /**
     * Check if claim is paid
     */
    public boolean isPaid() {
        return this == PAID;
    }

    /**
     * Check if claim is in FINAL state (IMMUTABLE)
     * APPROVED, REJECTED, or PAID claims cannot be modified
     */
    public boolean isFinal() {
        return this == APPROVED || this == REJECTED || this == PAID;
    }

    /**
     * Check if claim can transition to target status
     */
    public boolean canTransitionTo(InsuranceClaimStatus target) {
        return switch (this) {
            case DRAFT -> target == SUBMITTED;
            case SUBMITTED -> target == APPROVED || target == REJECTED;
            case APPROVED -> target == PAID;
            case REJECTED, PAID -> false; // Terminal states
        };
    }

    /**
     * Check if claim can be paid (must be APPROVED)
     */
    public boolean canBePaid() {
        return this == APPROVED;
    }
}
