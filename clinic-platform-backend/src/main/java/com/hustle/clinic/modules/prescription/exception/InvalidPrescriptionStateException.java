package com.hustle.clinic.modules.prescription.exception;

/**
 * Exception thrown when attempting invalid prescription state transition
 * 
 * Valid transitions:
 * - DRAFT → ISSUED
 * - DRAFT → CANCELLED
 * - ISSUED → DISPENSED
 * - ISSUED → CANCELLED
 */
public class InvalidPrescriptionStateException extends RuntimeException {
    public InvalidPrescriptionStateException(String message) {
        super(message);
    }
}
