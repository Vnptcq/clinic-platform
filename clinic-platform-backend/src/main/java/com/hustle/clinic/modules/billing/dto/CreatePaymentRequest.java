package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.PaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Request to create a new payment
 * 
 * Validation Rules:
 * - Invoice must be ISSUED
 * - Amount must be > 0
 * - Amount must not exceed remaining balance
 * - Payment method required
 * 
 * @param invoiceId - Invoice to pay
 * @param amount - Payment amount (must be > 0 and <= remaining balance)
 * @param method - Payment method
 * @param notes - Optional notes (transaction ID, reference, etc.)
 */
public record CreatePaymentRequest(
    @NotNull(message = "Invoice ID is required")
    UUID invoiceId,

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than 0")
    BigDecimal amount,

    @NotNull(message = "Payment method is required")
    PaymentMethod method,

    String notes
) {
}
