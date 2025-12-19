package com.hustle.clinic.modules.patient.dto;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Response DTO for insurance information
 */
public record InsuranceResponse(
    UUID id,
    UUID patientId,
    String patientName,
    String medicalRecordNumber,
    String provider,
    String policyNumber,
    LocalDate expiryDate,
    Integer coveragePercentage,
    Double maxCoverageAmount,
    Boolean isPrimary,
    Boolean isValid,
    String notes
) {}
