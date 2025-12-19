package com.hustle.clinic.modules.appointment.exception;

/**
 * Exception thrown when a queue already exists for an appointment
 */
public class QueueAlreadyExistsException extends RuntimeException {
    public QueueAlreadyExistsException(String message) {
        super(message);
    }
}
