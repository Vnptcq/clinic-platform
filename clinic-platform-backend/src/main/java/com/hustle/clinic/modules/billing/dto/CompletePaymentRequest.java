package com.hustle.clinic.modules.billing.dto;

import java.time.LocalDateTime;

/**
 * Request to complete a payment (PENDING → COMPLETED)
 * 
 * Workflow:
 * 1. Validates payment is PENDING
 * 2. Sets paid_at timestamp (default: NOW)
 * 3. Transitions to COMPLETED status
 * 4. Payment becomes IMMUTABLE
 * 5. Updates invoice balance
 * 6. May update invoice status to PAID if fully settled
 * 
 * @param paidAt - When payment was completed (optional, default NOW)
 */
public record CompletePaymentRequest(
    LocalDateTime paidAt
) {
    /**
     * Get paid_at with default to NOW if not provided
     */
    public LocalDateTime getPaidAtOrNow() {
        return paidAt != null ? paidAt : LocalDateTime.now();
    }
}
