package com.hustle.clinic.modules.service.dto;

import com.hustle.clinic.modules.service.enums.ServiceStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for service catalog response
 */
public record ServiceResponse(
    UUID id,
    UUID clinicId,
    UUID categoryId,
    String code,
    String name,
    String description,
    String unit,
    Boolean isControlled,
    Boolean requiresDoctor,
    ServiceStatus status,
    List<ServicePriceResponse> prices,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
