package com.hustle.clinic.modules.medical.dto;

import com.hustle.clinic.modules.service.enums.PriceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for adding a service to a medical record
 * 
 * Phase 4.2: Price is now automatically snapshot from ServiceCatalog
 * No need to pass price manually - system fetches current price
 */
public record AddMedicalServiceRequest(
    @NotNull(message = "Service catalog ID is required")
    UUID serviceCatalogId,

    UUID performerId,

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    Integer quantity,

    @NotNull(message = "Price type is required")
    PriceType priceType,

    String notes
) {
}
