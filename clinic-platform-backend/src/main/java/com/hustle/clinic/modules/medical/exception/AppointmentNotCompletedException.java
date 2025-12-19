package com.hustle.clinic.modules.medical.exception;

import com.hustle.clinic.common.exception.BusinessException;

/**
 * Exception thrown when appointment is not in COMPLETED status before creating medical record
 */
public class AppointmentNotCompletedException extends BusinessException {
    public AppointmentNotCompletedException(String message) {
        super("APPOINTMENT_NOT_COMPLETED", message);
    }
}
