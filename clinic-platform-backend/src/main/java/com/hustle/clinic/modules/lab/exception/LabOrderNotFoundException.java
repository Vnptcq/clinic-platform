package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when lab order is not found
 */
public class LabOrderNotFoundException extends RuntimeException {
    public LabOrderNotFoundException(String message) {
        super(message);
    }
}
