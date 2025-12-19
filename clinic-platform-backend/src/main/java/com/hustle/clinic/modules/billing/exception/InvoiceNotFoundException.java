package com.hustle.clinic.modules.billing.exception;

/**
 * Exception thrown when invoice is not found
 */
public class InvoiceNotFoundException extends RuntimeException {
    public InvoiceNotFoundException(String message) {
        super(message);
    }
}
