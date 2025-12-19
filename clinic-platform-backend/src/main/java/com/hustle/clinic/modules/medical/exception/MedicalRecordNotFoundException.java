package com.hustle.clinic.modules.medical.exception;

import com.hustle.clinic.common.exception.ResourceNotFoundException;

/**
 * Exception thrown when a medical record is not found
 */
public class MedicalRecordNotFoundException extends ResourceNotFoundException {
    public MedicalRecordNotFoundException(String message) {
        super(message);
    }
}
