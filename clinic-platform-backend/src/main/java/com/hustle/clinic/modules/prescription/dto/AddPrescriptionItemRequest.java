package com.hustle.clinic.modules.prescription.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for adding a medication item to prescription
 * 
 * CRITICAL:
 * - serviceCatalogId must be service_type = MEDICATION
 * - Automatically creates MedicalService with price snapshot
 * - Controlled medications require Doctor role
 */
public record AddPrescriptionItemRequest(
    @NotNull(message = "Service catalog ID is required")
    UUID serviceCatalogId, // Must be MEDICATION type

    @NotBlank(message = "Dosage is required")
    String dosage, // e.g., "500mg", "10ml"

    @NotBlank(message = "Frequency is required")
    String frequency, // e.g., "2 times/day", "Every 6 hours"

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    Integer durationDays,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    Integer quantity,

    String notes // Optional additional instructions
) {
}
