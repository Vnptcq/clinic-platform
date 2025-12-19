package com.hustle.clinic.modules.service.dto;

import com.hustle.clinic.modules.service.enums.PriceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * DTO for creating service in catalog
 */
public record CreateServiceRequest(
    @NotNull(message = "Category ID is required")
    UUID categoryId,

    @NotBlank(message = "Code is required")
    String code,

    @NotBlank(message = "Name is required")
    String name,

    String description,
    String unit,
    Boolean isControlled,
    Boolean requiresDoctor,

    @NotNull(message = "At least one price is required")
    List<ServicePriceInput> prices
) {
    public record ServicePriceInput(
        @NotNull(message = "Price type is required")
        PriceType priceType,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount,

        LocalDate effectiveFrom,
        LocalDate effectiveTo
    ) {}
}
