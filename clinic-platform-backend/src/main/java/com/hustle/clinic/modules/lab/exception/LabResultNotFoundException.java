package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when lab result is not found
 */
public class LabResultNotFoundException extends RuntimeException {
    public LabResultNotFoundException(String message) {
        super(message);
    }
}
