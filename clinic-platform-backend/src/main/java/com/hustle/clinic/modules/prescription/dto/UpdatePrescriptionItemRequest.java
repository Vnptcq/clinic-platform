package com.hustle.clinic.modules.prescription.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for updating a prescription item
 * 
 * Only allowed when prescription status = DRAFT
 */
public record UpdatePrescriptionItemRequest(
    @NotBlank(message = "Dosage is required")
    String dosage,

    @NotBlank(message = "Frequency is required")
    String frequency,

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    Integer durationDays,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    Integer quantity,

    String notes
) {
}
