package com.hustle.clinic.modules.prescription.exception;

/**
 * Exception thrown when prescription is not found
 */
public class PrescriptionNotFoundException extends RuntimeException {
    public PrescriptionNotFoundException(String message) {
        super(message);
    }
}
