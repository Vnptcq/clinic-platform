package com.hustle.clinic.modules.prescription.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * DTO for creating a new prescription
 * 
 * Creates prescription in DRAFT status
 * Automatically creates MedicalService entries with price snapshots for each item
 */
public record CreatePrescriptionRequest(
    @NotEmpty(message = "At least one prescription item is required")
    @Valid
    List<AddPrescriptionItemRequest> items
) {
}
