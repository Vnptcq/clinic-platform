package com.hustle.clinic.modules.appointment.exception;

/**
 * Exception thrown when attempting to create overlapping appointments
 */
public class AppointmentConflictException extends RuntimeException {
    public AppointmentConflictException(String message) {
        super(message);
    }
}
