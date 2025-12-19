package com.hustle.clinic.modules.patient.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for user-patient relationship
 */
public record UserPatientResponse(
    UUID id,
    UUID userId,
    String username,
    UUID patientId,
    String patientName,
    String medicalRecordNumber,
    String relationType,
    LocalDateTime linkedAt
) {}
