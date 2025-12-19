package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when lab result is already verified and cannot be modified
 */
public class LabResultVerifiedException extends RuntimeException {
    public LabResultVerifiedException(String message) {
        super(message);
    }
}
