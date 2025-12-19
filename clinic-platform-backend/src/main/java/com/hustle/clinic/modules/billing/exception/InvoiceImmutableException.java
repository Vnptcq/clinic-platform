package com.hustle.clinic.modules.billing.exception;

/**
 * Exception thrown when invoice is immutable and modification is attempted
 * 
 * ISSUED, PAID, and CANCELLED invoices are IMMUTABLE
 * Only DRAFT invoices can be modified
 */
public class InvoiceImmutableException extends RuntimeException {
    public InvoiceImmutableException(String message) {
        super(message);
    }
}
