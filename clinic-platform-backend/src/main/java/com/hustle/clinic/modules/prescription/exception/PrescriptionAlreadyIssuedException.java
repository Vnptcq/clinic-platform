package com.hustle.clinic.modules.prescription.exception;

/**
 * Exception thrown when attempting to modify an already issued prescription
 * 
 * ISSUED prescriptions are IMMUTABLE
 */
public class PrescriptionAlreadyIssuedException extends RuntimeException {
    public PrescriptionAlreadyIssuedException(String message) {
        super(message);
    }
}
