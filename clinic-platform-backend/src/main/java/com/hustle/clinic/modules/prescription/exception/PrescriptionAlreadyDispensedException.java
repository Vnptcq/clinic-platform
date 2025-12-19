package com.hustle.clinic.modules.prescription.exception;

/**
 * Exception thrown when attempting to modify an already dispensed prescription
 * 
 * DISPENSED prescriptions are in FINAL state and cannot be changed
 */
public class PrescriptionAlreadyDispensedException extends RuntimeException {
    public PrescriptionAlreadyDispensedException(String message) {
        super(message);
    }
}
