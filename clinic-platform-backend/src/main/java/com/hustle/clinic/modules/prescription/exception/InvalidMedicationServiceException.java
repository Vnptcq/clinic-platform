package com.hustle.clinic.modules.prescription.exception;

/**
 * Exception thrown when service is not a MEDICATION type
 * 
 * Only ServiceCatalog with service_type = MEDICATION can be used in prescriptions
 */
public class InvalidMedicationServiceException extends RuntimeException {
    public InvalidMedicationServiceException(String message) {
        super(message);
    }
}
