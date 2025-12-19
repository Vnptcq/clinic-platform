package com.hustle.clinic.modules.clinic.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for department data
 * 
 * @param id Department UUID
 * @param name Department name
 * @param code Department code
 * @param clinicId Parent clinic UUID
 * @param clinicName Parent clinic name
 * @param description Department description
 * @param createdAt Creation timestamp
 * @param updatedAt Last update timestamp
 */
public record DepartmentResponse(
    UUID id,
    String name,
    String code,
    UUID clinicId,
    String clinicName,
    String description,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
