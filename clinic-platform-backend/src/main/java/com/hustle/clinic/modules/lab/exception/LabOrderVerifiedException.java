package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when lab order is already verified and cannot be modified
 */
public class LabOrderVerifiedException extends RuntimeException {
    public LabOrderVerifiedException(String message) {
        super(message);
    }
}
