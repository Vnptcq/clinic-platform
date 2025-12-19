package com.hustle.clinic.modules.medical.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for medical record response
 */
public record MedicalRecordResponse(
    UUID id,
    UUID clinicId,
    UUID patientId,
    UUID doctorId,
    UUID appointmentId,
    String chiefComplaint,
    String icd10Main,
    String icd10Sub,
    String diagnosis,
    String treatmentPlan,
    Map<String, Object> vitalSignsJson,
    LocalDate followUpDate,
    Boolean isFinalized,
    String recordHash,
    LocalDateTime finalizedAt,
    UUID finalizedBy,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
