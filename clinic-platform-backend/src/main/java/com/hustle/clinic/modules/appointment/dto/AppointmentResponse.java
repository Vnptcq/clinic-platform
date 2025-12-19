package com.hustle.clinic.modules.appointment.dto;

import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * DTO for appointment response
 */
public record AppointmentResponse(
    UUID id,
    UUID clinicId,
    UUID patientId,
    UUID doctorId,
    UUID roomId,
    LocalDate appointmentDate,
    LocalTime startTime,
    LocalTime endTime,
    AppointmentStatus status,
    String reason,
    String notes,
    LocalDateTime checkedInAt,
    LocalDateTime startedAt,
    LocalDateTime completedAt,
    LocalDateTime cancelledAt,
    String cancellationReason,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
