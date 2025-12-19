package com.hustle.clinic.modules.billing.exception;

/**
 * Exception thrown when invoice already exists for appointment
 * 
 * CRITICAL RULE: ONE invoice per appointment (UNIQUE constraint)
 */
public class InvoiceAlreadyExistsException extends RuntimeException {
    public InvoiceAlreadyExistsException(String message) {
        super(message);
    }
}
