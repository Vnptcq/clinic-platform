package com.hustle.clinic.modules.prescription.dto;

import com.hustle.clinic.modules.prescription.enums.PrescriptionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Prescription response DTO
 */
public record PrescriptionResponse(
    UUID id,
    UUID clinicId,
    UUID medicalRecordId,
    UUID prescribedBy,
    PrescriptionStatus status,
    LocalDateTime issuedAt,
    LocalDateTime cancelledAt,
    String cancelledReason,
    List<PrescriptionItemResponse> items,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
