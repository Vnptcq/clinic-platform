package com.hustle.clinic.modules.billing.exception;

/**
 * Exception thrown when appointment is not eligible for invoice creation
 * 
 * Requirements:
 * - Appointment must exist
 * - Appointment must be COMPLETED
 * - Appointment must have associated MedicalRecord
 * - MedicalRecord must be finalized
 */
public class AppointmentNotEligibleException extends RuntimeException {
    public AppointmentNotEligibleException(String message) {
        super(message);
    }
}
