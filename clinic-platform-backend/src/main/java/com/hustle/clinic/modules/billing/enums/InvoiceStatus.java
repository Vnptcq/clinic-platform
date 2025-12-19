package com.hustle.clinic.modules.billing.enums;

/**
 * Invoice Status - Strict Workflow
 * 
 * DRAFT → ISSUED → PAID (or CANCELLED)
 * 
 * Status Rules:
 * - DRAFT: Can add/remove InvoiceItems
 * - ISSUED: ❌ Cannot modify items (IMMUTABLE content)
 * - PAID: ❌ Completely IMMUTABLE
 * - CANCELLED: ❌ IMMUTABLE, requires cancelled_reason
 */
public enum InvoiceStatus {
    /**
     * DRAFT: Invoice is being prepared
     * - Can add/remove items
     * - Can recalculate totals
     * - Can be cancelled
     */
    DRAFT,

    /**
     * ISSUED: Invoice has been issued to patient
     * - ❌ Cannot modify items
     * - ❌ Cannot change amounts
     * - Can transition to PAID or CANCELLED
     * - Has invoice_number and issued_at
     */
    ISSUED,

    /**
     * PAID: Invoice has been fully paid
     * - ❌ IMMUTABLE - no modifications allowed
     * - Final state (Phase 5.2 will handle payments)
     */
    PAID,

    /**
     * CANCELLED: Invoice has been cancelled
     * - ❌ IMMUTABLE - no modifications allowed
     * - Requires cancelled_reason
     * - Can only be cancelled before PAID
     */
    CANCELLED;

    /**
     * Check if invoice can be modified (add/remove items)
     */
    public boolean isModifiable() {
        return this == DRAFT;
    }

    /**
     * Check if invoice is in final state (no further changes allowed)
     */
    public boolean isFinal() {
        return this == PAID || this == CANCELLED;
    }

    /**
     * Check if invoice can be issued
     */
    public boolean canIssue() {
        return this == DRAFT;
    }

    /**
     * Check if invoice can be cancelled
     */
    public boolean canCancel() {
        return this == DRAFT || this == ISSUED;
    }

    /**
     * Check if invoice can be paid
     */
    public boolean canPay() {
        return this == ISSUED;
    }

    /**
     * Validate state transition
     */
    public boolean canTransitionTo(InvoiceStatus newStatus) {
        return switch (this) {
            case DRAFT -> newStatus == ISSUED || newStatus == CANCELLED;
            case ISSUED -> newStatus == PAID || newStatus == CANCELLED;
            case PAID, CANCELLED -> false; // Final states
        };
    }
}
