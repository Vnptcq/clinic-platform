package com.hustle.clinic.modules.billing.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to fail a payment (PENDING → FAILED)
 * 
 * Workflow:
 * 1. Validates payment is PENDING
 * 2. Sets failure_reason (REQUIRED)
 * 3. Transitions to FAILED status
 * 4. Does NOT affect invoice balance
 * 5. Payment becomes FINAL (immutable)
 * 
 * Use cases:
 * - Payment gateway declined
 * - Insufficient funds
 * - Network timeout
 * - Card validation failed
 * 
 * @param failureReason - Why payment failed (REQUIRED)
 */
public record FailPaymentRequest(
    @NotBlank(message = "Failure reason is required")
    String failureReason
) {}
