package com.hustle.clinic.modules.lab.dto;

import com.hustle.clinic.modules.lab.enums.LabOrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Lab order response DTO
 */
public record LabOrderResponse(
    UUID id,
    UUID clinicId,
    UUID medicalRecordId,
    UUID orderedBy,
    LabOrderStatus status,
    LocalDateTime orderedAt,
    UUID verifiedBy,
    LocalDateTime verifiedAt,
    String notes,
    List<LabOrderItemResponse> items,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
