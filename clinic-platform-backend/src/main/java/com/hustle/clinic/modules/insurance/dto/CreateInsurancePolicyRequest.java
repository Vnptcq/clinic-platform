package com.hustle.clinic.modules.insurance.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request to create insurance policy - Phase 5.3 Insurance Core
 * 
 * @param providerName - Insurance provider (e.g., "Bảo Hiểm Xã Hội")
 * @param policyNumber - Policy/card number from insurance company
 * @param patientId - Patient UUID
 * @param validFrom - Policy start date
 * @param validTo - Policy end date (must be after validFrom)
 */
public record CreateInsurancePolicyRequest(
    @NotBlank(message = "Provider name is required")
    String providerName,

    @NotBlank(message = "Policy number is required")
    String policyNumber,

    @NotNull(message = "Patient ID is required")
    UUID patientId,

    @NotNull(message = "Valid from date is required")
    LocalDate validFrom,

    @NotNull(message = "Valid to date is required")
    @Future(message = "Valid to date must be in the future")
    LocalDate validTo
) {
    /**
     * Validate date range
     */
    public boolean isValidDateRange() {
        return validTo.isAfter(validFrom);
    }
}
