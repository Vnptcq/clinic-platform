package com.hustle.clinic.modules.billing.exception;

import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.PaymentStatus;

/**
 * Thrown when attempting to modify a payment in FINAL state
 * 
 * Business rules:
 * - COMPLETED payments are FINANCIALLY IMMUTABLE
 * - FAILED payments cannot be modified (audit trail)
 * - CANCELLED payments cannot be modified (audit trail)
 * - Only PENDING payments can transition to other states
 * 
 * Use cases:
 * - Attempting to complete already COMPLETED payment
 * - Attempting to fail already FAILED payment
 * - Attempting to cancel COMPLETED payment
 * - Attempting to modify FAILED or CANCELLED payment
 */
public class PaymentAlreadyFinalException extends RuntimeException {
    public PaymentAlreadyFinalException(UUID paymentId, PaymentStatus currentStatus) {
        super(String.format(
            "Payment %s is already in final state: %s. Final payments cannot be modified.",
            paymentId,
            currentStatus
        ));
    }

    public PaymentAlreadyFinalException(UUID paymentId, PaymentStatus currentStatus, PaymentStatus attemptedStatus) {
        super(String.format(
            "Cannot transition payment %s from %s to %s. Final payments are immutable.",
            paymentId,
            currentStatus,
            attemptedStatus
        ));
    }
}
