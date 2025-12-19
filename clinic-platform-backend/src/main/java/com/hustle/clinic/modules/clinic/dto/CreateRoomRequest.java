package com.hustle.clinic.modules.clinic.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a new room
 * 
 * @param name Room name (required, 2-200 characters)
 * @param roomNumber Room number (required, 1-50 characters, unique per department)
 * @param departmentId Parent department UUID (required)
 * @param description Room description (optional, max 500 characters)
 * @param capacity Room capacity (optional, minimum 1)
 */
public record CreateRoomRequest(
    @NotBlank(message = "Room name is required")
    @Size(min = 2, max = 200, message = "Room name must be between 2 and 200 characters")
    String name,
    
    @NotBlank(message = "Room number is required")
    @Size(min = 1, max = 50, message = "Room number must be between 1 and 50 characters")
    String roomNumber,
    
    @NotNull(message = "Department ID is required")
    UUID departmentId,
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    String description,
    
    @Min(value = 1, message = "Capacity must be at least 1")
    Integer capacity
) {}
