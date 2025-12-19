package com.hustle.clinic.modules.billing.exception;

/**
 * Exception thrown when invoice has no items
 * 
 * Cannot issue empty invoice
 */
public class EmptyInvoiceException extends RuntimeException {
    public EmptyInvoiceException(String message) {
        super(message);
    }
}
