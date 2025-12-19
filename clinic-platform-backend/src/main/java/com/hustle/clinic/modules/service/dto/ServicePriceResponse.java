package com.hustle.clinic.modules.service.dto;

import com.hustle.clinic.modules.service.enums.PriceType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for service price response
 */
public record ServicePriceResponse(
    UUID id,
    UUID serviceId,
    PriceType priceType,
    BigDecimal amount,
    LocalDate effectiveFrom,
    LocalDate effectiveTo,
    Boolean isCurrentlyEffective
) {
}
