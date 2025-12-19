package com.hustle.clinic.modules.billing.exception;

/**
 * Exception thrown when attempting invalid invoice state transition
 * 
 * Valid transitions:
 * - DRAFT → ISSUED
 * - DRAFT → CANCELLED
 * - ISSUED → PAID
 * - ISSUED → CANCELLED
 * - PAID → (none, final state)
 * - CANCELLED → (none, final state)
 */
public class InvalidInvoiceStateException extends RuntimeException {
    public InvalidInvoiceStateException(String message) {
        super(message);
    }
}
