package com.hustle.clinic.modules.prescription.enums;

/**
 * Prescription workflow status
 * 
 * WORKFLOW: DRAFT → ISSUED → DISPENSED
 *                  ↓
 *              CANCELLED
 * 
 * RULES:
 * - DRAFT: Can add/update/remove items
 * - ISSUED: IMMUTABLE content, ready for dispensing
 * - DISPENSED: Pharmacy confirmed dispensing, FINAL state
 * - CANCELLED: Can cancel before DISPENSED, reason REQUIRED
 */
public enum PrescriptionStatus {
    /**
     * Initial state - prescription can be modified
     * Only Doctor can edit
     */
    DRAFT,

    /**
     * Doctor confirmed prescription
     * Content is IMMUTABLE
     * MedicalService entries already created (price snapshots)
     */
    ISSUED,

    /**
     * Pharmacy confirmed medication dispensed
     * FINAL state - no modifications allowed
     */
    DISPENSED,

    /**
     * Prescription cancelled before dispensing
     * Reason REQUIRED in cancelled_reason field
     */
    CANCELLED;

    /**
     * Check if prescription is modifiable
     */
    public boolean isModifiable() {
        return this == DRAFT;
    }

    /**
     * Check if prescription is issued and ready for dispensing
     */
    public boolean isIssued() {
        return this == ISSUED;
    }

    /**
     * Check if prescription is in final state (cannot be changed)
     */
    public boolean isFinal() {
        return this == DISPENSED || this == CANCELLED;
    }

    /**
     * Validate state transition
     */
    public boolean canTransitionTo(PrescriptionStatus newStatus) {
        return switch (this) {
            case DRAFT -> newStatus == ISSUED || newStatus == CANCELLED;
            case ISSUED -> newStatus == DISPENSED || newStatus == CANCELLED;
            case DISPENSED, CANCELLED -> false; // FINAL states
        };
    }
}
