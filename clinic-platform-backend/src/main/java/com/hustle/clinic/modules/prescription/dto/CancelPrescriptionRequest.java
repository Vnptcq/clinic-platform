package com.hustle.clinic.modules.prescription.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for cancelling a prescription
 * 
 * Can only cancel before DISPENSED
 * Reason is REQUIRED
 */
public record CancelPrescriptionRequest(
    @NotBlank(message = "Cancellation reason is required")
    String reason
) {
}
