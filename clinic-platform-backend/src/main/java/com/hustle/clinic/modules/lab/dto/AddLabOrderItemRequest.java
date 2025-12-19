package com.hustle.clinic.modules.lab.dto;

import com.hustle.clinic.modules.lab.enums.LabPriority;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Request to add lab test item to lab order
 */
public record AddLabOrderItemRequest(
    @NotNull(message = "Service catalog ID is required")
    UUID serviceCatalogId,
    
    @NotNull(message = "Sample type is required")
    String sampleType,
    
    @NotNull(message = "Priority is required")
    LabPriority priority,
    
    Integer quantity
) {
}
