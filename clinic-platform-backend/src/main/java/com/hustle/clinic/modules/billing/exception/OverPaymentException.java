package com.hustle.clinic.modules.billing.exception;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Thrown when payment would cause invoice overpayment
 * 
 * Business rules:
 * - Invoice total is SOURCE OF TRUTH
 * - totalPaid = SUM(COMPLETED payments)
 * - remainingBalance = invoiceTotal - totalPaid
 * - New payment amount MUST be <= remainingBalance
 * - Overpayment is STRICTLY FORBIDDEN
 * 
 * Use cases:
 * - Payment amount exceeds remaining balance
 * - Multiple concurrent payments attempting to pay same balance
 * - Race condition where invoice was paid between validation and completion
 */
public class OverPaymentException extends RuntimeException {
    public OverPaymentException(
        UUID invoiceId,
        BigDecimal invoiceTotal,
        BigDecimal totalPaid,
        BigDecimal remainingBalance,
        BigDecimal attemptedAmount
    ) {
        super(String.format(
            "Overpayment detected for invoice %s. " +
            "Invoice total: %s, Already paid: %s, Remaining: %s, Attempted: %s. " +
            "Payment amount must not exceed remaining balance.",
            invoiceId,
            invoiceTotal,
            totalPaid,
            remainingBalance,
            attemptedAmount
        ));
    }
}
