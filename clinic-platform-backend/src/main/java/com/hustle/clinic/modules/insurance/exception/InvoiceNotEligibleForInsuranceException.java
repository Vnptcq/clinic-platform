package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

/**
 * Thrown when invoice is not eligible for insurance claim
 * 
 * Requirements:
 * - Invoice must be ISSUED (not DRAFT, PAID, or CANCELLED)
 * - Invoice must not already have a claim
 */
public class InvoiceNotEligibleForInsuranceException extends RuntimeException {
    public InvoiceNotEligibleForInsuranceException(UUID invoiceId, InvoiceStatus status) {
        super(String.format(
            "Invoice %s is not eligible for insurance claim. Current status: %s. Only ISSUED invoices can have claims.",
            invoiceId,
            status
        ));
    }

    public InvoiceNotEligibleForInsuranceException(UUID invoiceId, String reason) {
        super(String.format(
            "Invoice %s is not eligible for insurance claim: %s",
            invoiceId,
            reason
        ));
    }

    public InvoiceNotEligibleForInsuranceException(String message) {
        super(message);
    }
}
