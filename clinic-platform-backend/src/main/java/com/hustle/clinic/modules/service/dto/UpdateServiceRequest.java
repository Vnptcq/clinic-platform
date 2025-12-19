package com.hustle.clinic.modules.service.dto;

import com.hustle.clinic.modules.service.enums.ServiceStatus;

import java.util.UUID;

/**
 * DTO for updating service catalog
 */
public record UpdateServiceRequest(
    String name,
    String description,
    String unit,
    Boolean isControlled,
    Boolean requiresDoctor,
    ServiceStatus status
) {
}
