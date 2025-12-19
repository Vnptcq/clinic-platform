package com.hustle.clinic.modules.insurance.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.InsuranceCoverageType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Request to add coverage to insurance policy - Phase 5.3 Insurance Core
 * 
 * @param serviceCatalogId - Which service is covered
 * @param coverageType - PERCENTAGE or FIXED_AMOUNT
 * @param coverageValue - For PERCENTAGE: 0-100, For FIXED_AMOUNT: absolute amount
 * @param maxAmountPerService - Optional ceiling (NULL = no limit)
 */
public record AddInsuranceCoverageRequest(
    @NotNull(message = "Service catalog ID is required")
    UUID serviceCatalogId,

    @NotNull(message = "Coverage type is required")
    InsuranceCoverageType coverageType,

    @NotNull(message = "Coverage value is required")
    @DecimalMin(value = "0.01", message = "Coverage value must be greater than 0")
    BigDecimal coverageValue,

    BigDecimal maxAmountPerService
) {
    /**
     * Validate percentage is within 0-100
     */
    public boolean isValidPercentage() {
        if (coverageType == InsuranceCoverageType.PERCENTAGE) {
            return coverageValue.compareTo(BigDecimal.ZERO) >= 0 
                && coverageValue.compareTo(BigDecimal.valueOf(100)) <= 100;
        }
        return true;
    }
}
