package com.hustle.clinic.modules.patient.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a new patient
 */
public record CreatePatientRequest(
    @NotNull(message = "Clinic ID is required")
    UUID clinicId,
    
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 200, message = "Full name must be between 2 and 200 characters")
    String fullName,
    
    @Past(message = "Date of birth must be in the past")
    LocalDate dob,
    
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE, or OTHER")
    String gender,
    
    @Pattern(regexp = "^(A|B|AB|O)[+-]?$", message = "Invalid blood type format")
    String bloodType,
    
    @DecimalMin(value = "0.0", message = "Height must be positive")
    @DecimalMax(value = "300.0", message = "Height must be less than 300 cm")
    Double height,
    
    @DecimalMin(value = "0.0", message = "Weight must be positive")
    @DecimalMax(value = "500.0", message = "Weight must be less than 500 kg")
    Double weight,
    
    @Pattern(regexp = "^[0-9+\\-\\s()]*$", message = "Invalid phone format")
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    String phone,
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    String email,
    
    @Size(max = 500, message = "Address must not exceed 500 characters")
    String address,
    
    String chronicDiseases,
    
    String allergiesText,
    
    @Size(max = 200, message = "Emergency contact name must not exceed 200 characters")
    String emergencyContactName,
    
    @Pattern(regexp = "^[0-9+\\-\\s()]*$", message = "Invalid emergency phone format")
    @Size(max = 20, message = "Emergency phone must not exceed 20 characters")
    String emergencyContactPhone,
    
    String notes
) {}
