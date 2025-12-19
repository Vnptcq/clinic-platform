package com.hustle.clinic.modules.appointment.exception;

/**
 * Exception thrown when an invalid appointment status transition is attempted
 */
public class InvalidAppointmentStatusException extends RuntimeException {
    public InvalidAppointmentStatusException(String message) {
        super(message);
    }
}
