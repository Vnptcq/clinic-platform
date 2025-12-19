package com.hustle.clinic.modules.billing.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to cancel an invoice
 * 
 * Workflow:
 * 1. Validates invoice is not PAID
 * 2. Sets cancelled_reason (REQUIRED)
 * 3. Sets cancelled_at timestamp
 * 4. Transitions to CANCELLED status
 * 5. Invoice becomes IMMUTABLE after cancellation
 * 
 * @param reason - Reason for cancellation (REQUIRED)
 */
public record CancelInvoiceRequest(
    @NotBlank(message = "Cancellation reason is required")
    String reason
) {
    // Examples of cancellation reasons:
    // - "Patient refused treatment"
    // - "Billing error - incorrect items"
    // - "Duplicate invoice"
    // - "Service not provided"
}
