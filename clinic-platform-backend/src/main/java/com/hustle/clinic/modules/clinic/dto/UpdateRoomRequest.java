package com.hustle.clinic.modules.clinic.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing room
 * All fields are optional - only provided fields will be updated
 * 
 * @param name Room name (optional, 2-200 characters)
 * @param description Room description (optional, max 500 characters)
 * @param capacity Room capacity (optional, minimum 1)
 */
public record UpdateRoomRequest(
    @Size(min = 2, max = 200, message = "Room name must be between 2 and 200 characters")
    String name,
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    String description,
    
    @Min(value = 1, message = "Capacity must be at least 1")
    Integer capacity
) {}
