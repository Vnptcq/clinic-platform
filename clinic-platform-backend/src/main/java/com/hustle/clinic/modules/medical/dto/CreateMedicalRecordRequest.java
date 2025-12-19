package com.hustle.clinic.modules.medical.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for creating a new medical record
 */
public record CreateMedicalRecordRequest(
    @NotNull(message = "Patient ID is required")
    UUID patientId,

    @NotNull(message = "Appointment ID is required")
    UUID appointmentId,

    @NotBlank(message = "Chief complaint is required")
    String chiefComplaint,

    String icd10Main,
    String icd10Sub,
    String diagnosis,
    String treatmentPlan,
    Map<String, Object> vitalSignsJson,
    LocalDate followUpDate
) {
}
