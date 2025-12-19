package com.hustle.clinic.modules.clinic.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new department
 * 
 * @param name Department name (required, 2-200 characters)
 * @param code Department code (required, 2-50 characters, alphanumeric and underscores, unique per clinic)
 * @param clinicId Parent clinic UUID (required)
 * @param description Department description (optional, max 500 characters)
 */
public record CreateDepartmentRequest(
    @NotBlank(message = "Department name is required")
    @Size(min = 2, max = 200, message = "Department name must be between 2 and 200 characters")
    String name,
    
    @NotBlank(message = "Department code is required")
    @Size(min = 2, max = 50, message = "Department code must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Department code must contain only uppercase letters, numbers, and underscores")
    String code,
    
    @NotNull(message = "Clinic ID is required")
    UUID clinicId,
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    String description
) {}
