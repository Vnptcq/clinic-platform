package com.hustle.clinic.modules.insurance.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.InsurancePolicyStatus;

/**
 * Insurance Policy response DTO - Phase 5.3 Insurance Core
 * 
 * @param id - Policy UUID
 * @param clinicId - Clinic UUID
 * @param providerName - Insurance provider
 * @param policyNumber - Policy/card number
 * @param patientId - Patient UUID
 * @param validFrom - Policy start date
 * @param validTo - Policy end date
 * @param status - ACTIVE, SUSPENDED, or EXPIRED
 * @param isActiveAndValid - Computed: ACTIVE + within validity period
 * @param createdAt - Creation timestamp
 * @param updatedAt - Last update timestamp
 */
public record InsurancePolicyResponse(
    UUID id,
    UUID clinicId,
    String providerName,
    String policyNumber,
    UUID patientId,
    LocalDate validFrom,
    LocalDate validTo,
    InsurancePolicyStatus status,
    boolean isActiveAndValid,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
