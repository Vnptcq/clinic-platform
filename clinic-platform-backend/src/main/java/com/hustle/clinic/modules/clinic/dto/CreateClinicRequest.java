package com.hustle.clinic.modules.clinic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new clinic
 * 
 * @param name Clinic name (required, 2-200 characters)
 * @param code Unique clinic code (required, 2-50 characters, alphanumeric and underscores)
 * @param address Physical address (optional, max 500 characters)
 * @param phone Contact phone (optional, max 20 characters)
 * @param email Contact email (optional, valid email format)
 */
public record CreateClinicRequest(
    @NotBlank(message = "Clinic name is required")
    @Size(min = 2, max = 200, message = "Clinic name must be between 2 and 200 characters")
    String name,
    
    @NotBlank(message = "Clinic code is required")
    @Size(min = 2, max = 50, message = "Clinic code must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Clinic code must contain only uppercase letters, numbers, and underscores")
    String code,
    
    @Size(max = 500, message = "Address must not exceed 500 characters")
    String address,
    
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    String phone,
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    String email
) {}
