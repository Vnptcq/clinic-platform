package com.hustle.clinic.modules.staff.dto;

import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Request DTO for updating a work shift
 * All fields are optional - only provided fields will be updated
 * 
 * @param dayOfWeek Day of the week (optional)
 * @param startTime Shift start time (optional)
 * @param endTime Shift end time (optional)
 * @param notes Optional notes (max 500 characters)
 */
public record UpdateWorkShiftRequest(
    DayOfWeek dayOfWeek,
    
    LocalTime startTime,
    
    LocalTime endTime,
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    String notes
) {}
