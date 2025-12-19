package com.hustle.clinic.modules.patient.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for patient information
 */
public record PatientResponse(
    UUID id,
    UUID clinicId,
    String clinicName,
    String medicalRecordNumber,
    String fullName,
    LocalDate dob,
    String gender,
    String bloodType,
    Double height,
    Double weight,
    String phone,
    String email,
    String address,
    String chronicDiseases,
    String allergiesText,
    String emergencyContactName,
    String emergencyContactPhone,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
