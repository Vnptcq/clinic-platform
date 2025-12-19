package com.hustle.clinic.modules.prescription.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Prescription item response DTO
 */
public record PrescriptionItemResponse(
    UUID id,
    UUID prescriptionId,
    UUID serviceCatalogId,
    UUID medicalServiceId,
    String dosage,
    String frequency,
    Integer durationDays,
    Integer quantity,
    String notes,
    Boolean isDispensed,
    LocalDateTime dispensedAt,
    LocalDateTime createdAt
) {
}
