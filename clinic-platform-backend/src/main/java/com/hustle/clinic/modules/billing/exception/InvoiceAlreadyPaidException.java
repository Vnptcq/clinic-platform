package com.hustle.clinic.modules.billing.exception;

import java.util.UUID;

/**
 * Thrown when attempting to create payment for already fully paid invoice
 * 
 * Business rules:
 * - Invoice status = PAID when totalPaid == invoiceTotal
 * - PAID invoices cannot accept new payments
 * - remainingBalance = 0 for PAID invoices
 * 
 * Use cases:
 * - Attempting to create payment on PAID invoice
 * - Race condition where invoice was fully paid after validation
 * - UI allowed payment creation on stale invoice data
 */
public class InvoiceAlreadyPaidException extends RuntimeException {
    public InvoiceAlreadyPaidException(UUID invoiceId) {
        super(String.format(
            "Invoice %s is already fully paid. Cannot create additional payments.",
            invoiceId
        ));
    }
}
