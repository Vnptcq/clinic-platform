package com.hustle.clinic.modules.medical.dto;

import java.time.LocalDate;
import java.util.Map;

/**
 * DTO for updating a medical record
 * Only works when is_finalized = false
 */
public record UpdateMedicalRecordRequest(
    String chiefComplaint,
    String icd10Main,
    String icd10Sub,
    String diagnosis,
    String treatmentPlan,
    Map<String, Object> vitalSignsJson,
    LocalDate followUpDate
) {
}
