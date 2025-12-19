package com.hustle.clinic.modules.billing.exception;

import java.util.UUID;

/**
 * Thrown when payment not found
 * 
 * Use cases:
 * - Payment ID doesn't exist
 * - Payment exists but belongs to different clinic
 * - Payment was deleted (should never happen)
 */
public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(UUID paymentId) {
        super("Payment not found with id: " + paymentId);
    }

    public PaymentNotFoundException(String paymentReference) {
        super("Payment not found with reference: " + paymentReference);
    }
}
