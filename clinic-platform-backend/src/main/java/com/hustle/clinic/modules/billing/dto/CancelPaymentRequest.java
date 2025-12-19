package com.hustle.clinic.modules.billing.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to cancel a payment (PENDING → CANCELLED)
 * 
 * Workflow:
 * 1. Validates payment is PENDING
 * 2. Sets cancellation reason (REQUIRED)
 * 3. Transitions to CANCELLED status
 * 4. Does NOT affect invoice balance
 * 5. Payment becomes FINAL (immutable)
 * 
 * Use cases:
 * - User cancelled payment
 * - Duplicate payment detected
 * - Invoice cancelled before payment processed
 * - Payment initiated in error
 * 
 * @param reason - Why payment was cancelled (REQUIRED)
 */
public record CancelPaymentRequest(
    @NotBlank(message = "Cancellation reason is required")
    String reason
) {}
