package com.hustle.clinic.modules.staff.dto;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Response DTO for work shift data
 * 
 * @param id WorkShift UUID
 * @param staffId Staff UUID
 * @param staffName Staff member's name
 * @param clinicId Clinic UUID
 * @param clinicName Clinic name
 * @param dayOfWeek Day of the week
 * @param startTime Shift start time
 * @param endTime Shift end time
 * @param notes Optional notes
 * @param createdAt Creation timestamp
 * @param updatedAt Last update timestamp
 */
public record WorkShiftResponse(
    UUID id,
    UUID staffId,
    String staffName,
    UUID clinicId,
    String clinicName,
    DayOfWeek dayOfWeek,
    LocalTime startTime,
    LocalTime endTime,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
