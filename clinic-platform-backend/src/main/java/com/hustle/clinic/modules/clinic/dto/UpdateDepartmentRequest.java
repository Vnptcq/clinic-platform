package com.hustle.clinic.modules.clinic.dto;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing department
 * All fields are optional - only provided fields will be updated
 * 
 * @param name Department name (optional, 2-200 characters)
 * @param description Department description (optional, max 500 characters)
 */
public record UpdateDepartmentRequest(
    @Size(min = 2, max = 200, message = "Department name must be between 2 and 200 characters")
    String name,
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    String description
) {}
