package com.hustle.clinic.modules.appointment.dto;

import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * DTO for creating a new appointment
 */
public record CreateAppointmentRequest(
    @NotNull(message = "Patient ID is required")
    UUID patientId,

    @NotNull(message = "Doctor ID is required")
    UUID doctorId,

    UUID roomId,

    @NotNull(message = "Appointment date is required")
    LocalDate appointmentDate,

    @NotNull(message = "Start time is required")
    LocalTime startTime,

    @NotNull(message = "End time is required")
    LocalTime endTime,

    String reason,

    String notes
) {
}
