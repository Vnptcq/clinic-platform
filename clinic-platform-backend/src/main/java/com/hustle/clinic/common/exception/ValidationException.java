package com.hustle.clinic.common.exception;

/**
 * Exception thrown when validation fails
 */
public class ValidationException extends BusinessException {
    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }

    public ValidationException(String field, String message) {
        super("VALIDATION_ERROR", String.format("%s: %s", field, message));
    }
}
