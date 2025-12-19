package com.hustle.clinic.modules.billing.exception;

import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

/**
 * Thrown when trying to create payment for invoice that cannot accept payments
 * 
 * Business rules:
 * - Only ISSUED invoices can accept payments
 * - DRAFT invoices must be issued first
 * - PAID invoices cannot accept more payments
 * - CANCELLED invoices cannot accept payments
 * 
 * Use cases:
 * - Attempted payment on DRAFT invoice
 * - Attempted payment on CANCELLED invoice
 * - Attempted payment on already PAID invoice
 */
public class InvoiceNotPayableException extends RuntimeException {
    public InvoiceNotPayableException(UUID invoiceId, InvoiceStatus currentStatus) {
        super(String.format(
            "Invoice %s is not payable. Current status: %s. Only ISSUED invoices can accept payments.",
            invoiceId,
            currentStatus
        ));
    }

    public InvoiceNotPayableException(UUID invoiceId, String reason) {
        super(String.format("Invoice %s is not payable: %s", invoiceId, reason));
    }
}
