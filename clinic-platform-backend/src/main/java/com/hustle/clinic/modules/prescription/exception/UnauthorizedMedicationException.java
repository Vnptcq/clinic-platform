package com.hustle.clinic.modules.prescription.exception;

/**
 * Exception thrown when user attempts to prescribe controlled medication without authorization
 * 
 * Controlled medications (is_controlled = true) can only be prescribed by Doctor role
 */
public class UnauthorizedMedicationException extends RuntimeException {
    public UnauthorizedMedicationException(String message) {
        super(message);
    }
}
