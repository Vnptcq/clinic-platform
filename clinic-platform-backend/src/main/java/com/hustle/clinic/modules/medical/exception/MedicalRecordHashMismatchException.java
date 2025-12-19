package com.hustle.clinic.modules.medical.exception;

import com.hustle.clinic.common.exception.BusinessException;

/**
 * Exception thrown when medical record hash verification fails
 */
public class MedicalRecordHashMismatchException extends BusinessException {
    public MedicalRecordHashMismatchException(String message) {
        super("MEDICAL_RECORD_HASH_MISMATCH", message);
    }
}
