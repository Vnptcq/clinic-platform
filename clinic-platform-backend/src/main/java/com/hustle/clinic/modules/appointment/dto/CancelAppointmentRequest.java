package com.hustle.clinic.modules.appointment.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for cancelling an appointment
 */
public record CancelAppointmentRequest(
    @NotBlank(message = "Cancellation reason is required")
    String cancellationReason
) {
}
