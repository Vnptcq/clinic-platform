package com.hustle.clinic.modules.clinic.dto;

import com.hustle.clinic.common.enums.Status;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing clinic
 * All fields are optional - only provided fields will be updated
 * 
 * @param name Clinic name (optional, 2-200 characters)
 * @param address Physical address (optional, max 500 characters)
 * @param phone Contact phone (optional, max 20 characters)
 * @param email Contact email (optional, valid email format)
 * @param status Clinic status (optional)
 */
public record UpdateClinicRequest(
    @Size(min = 2, max = 200, message = "Clinic name must be between 2 and 200 characters")
    String name,
    
    @Size(max = 500, message = "Address must not exceed 500 characters")
    String address,
    
    @Size(max = 20, message = "Phone must not exceed 20 characters")
    String phone,
    
    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    String email,
    
    Status status
) {}
