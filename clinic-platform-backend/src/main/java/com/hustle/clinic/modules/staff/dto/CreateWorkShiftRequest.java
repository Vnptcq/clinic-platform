package com.hustle.clinic.modules.staff.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Request DTO for creating a work shift
 * 
 * @param staffId Staff UUID (required)
 * @param dayOfWeek Day of the week (required)
 * @param startTime Shift start time (required)
 * @param endTime Shift end time (required)
 * @param notes Optional notes (max 500 characters)
 */
public record CreateWorkShiftRequest(
    @NotNull(message = "Staff ID is required")
    UUID staffId,
    
    @NotNull(message = "Day of week is required")
    DayOfWeek dayOfWeek,
    
    @NotNull(message = "Start time is required")
    LocalTime startTime,
    
    @NotNull(message = "End time is required")
    LocalTime endTime,
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    String notes
) {}
