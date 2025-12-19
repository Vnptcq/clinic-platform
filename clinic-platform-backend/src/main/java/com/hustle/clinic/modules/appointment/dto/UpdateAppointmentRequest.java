package com.hustle.clinic.modules.appointment.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * DTO for updating an appointment
 */
public record UpdateAppointmentRequest(
    UUID doctorId,
    UUID roomId,
    LocalDate appointmentDate,
    LocalTime startTime,
    LocalTime endTime,
    String reason,
    String notes
) {
}
