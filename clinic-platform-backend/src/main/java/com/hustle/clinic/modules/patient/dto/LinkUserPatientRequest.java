package com.hustle.clinic.modules.patient.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for linking a user to a patient
 */
public record LinkUserPatientRequest(
    @NotNull(message = "User ID is required")
    UUID userId,
    
    @NotBlank(message = "Relation type is required")
    @Pattern(regexp = "^(SELF|PARENT|CHILD|SPOUSE|GUARDIAN|OTHER)$", 
        message = "Relation type must be SELF, PARENT, CHILD, SPOUSE, GUARDIAN, or OTHER")
    @Size(max = 20, message = "Relation type must not exceed 20 characters")
    String relationType
) {}
