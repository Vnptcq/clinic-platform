package com.hustle.clinic.modules.medical.exception;

import com.hustle.clinic.common.exception.BusinessException;

/**
 * Exception thrown when attempting to modify a finalized medical record
 */
public class MedicalRecordFinalizedException extends BusinessException {
    public MedicalRecordFinalizedException(String message) {
        super("MEDICAL_RECORD_FINALIZED", message);
    }
}
