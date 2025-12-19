package com.hustle.clinic.modules.billing.exception;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Thrown when payment amount is invalid
 * 
 * Business rules:
 * - Payment amount MUST be > 0
 * - Payment amount MUST be <= remaining balance
 * - Overpayment is STRICTLY FORBIDDEN
 * 
 * Use cases:
 * - Amount is zero or negative
 * - Amount exceeds remaining invoice balance
 * - Amount precision exceeds 2 decimal places
 */
public class InvalidPaymentAmountException extends RuntimeException {
    public InvalidPaymentAmountException(String message) {
        super(message);
    }

    public static InvalidPaymentAmountException zeroOrNegative(BigDecimal amount) {
        return new InvalidPaymentAmountException(
            String.format("Payment amount must be greater than zero. Provided: %s", amount)
        );
    }

    public static InvalidPaymentAmountException exceedsBalance(
        UUID invoiceId,
        BigDecimal amount,
        BigDecimal remainingBalance
    ) {
        return new InvalidPaymentAmountException(
            String.format(
                "Payment amount %s exceeds remaining balance %s for invoice %s. Overpayment is not allowed.",
                amount,
                remainingBalance,
                invoiceId
            )
        );
    }
}
