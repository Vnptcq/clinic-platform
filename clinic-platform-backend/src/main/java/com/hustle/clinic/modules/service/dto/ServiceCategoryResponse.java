package com.hustle.clinic.modules.service.dto;

import com.hustle.clinic.modules.service.enums.ServiceType;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for service category response
 */
public record ServiceCategoryResponse(
    UUID id,
    UUID clinicId,
    String code,
    String name,
    ServiceType serviceType,
    Boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
