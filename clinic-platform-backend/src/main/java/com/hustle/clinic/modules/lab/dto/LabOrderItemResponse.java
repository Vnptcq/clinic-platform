package com.hustle.clinic.modules.lab.dto;

import com.hustle.clinic.modules.lab.enums.LabPriority;
import com.hustle.clinic.modules.lab.enums.LabTestStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Lab order item response DTO
 */
public record LabOrderItemResponse(
    UUID id,
    UUID labOrderId,
    UUID serviceCatalogId,
    UUID medicalServiceId,
    String sampleType,
    LabPriority priority,
    LabTestStatus status,
    LabResultResponse result,
    LocalDateTime createdAt
) {
}
