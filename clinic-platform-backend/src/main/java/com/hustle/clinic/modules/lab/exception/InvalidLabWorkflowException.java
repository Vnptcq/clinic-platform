package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when invalid lab workflow transition is attempted
 */
public class InvalidLabWorkflowException extends RuntimeException {
    public InvalidLabWorkflowException(String message) {
        super(message);
    }
}
