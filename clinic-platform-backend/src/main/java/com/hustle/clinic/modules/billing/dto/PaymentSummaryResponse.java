package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.PaymentMethod;
import com.hustle.clinic.modules.billing.enums.PaymentStatus;

/**
 * Lightweight payment summary for lists
 * 
 * Returns essential payment information without full audit trail.
 * 
 * Use for:
 * - Payment lists
 * - Invoice payment history
 * - Dashboard summaries
 * 
 * @param id - Payment UUID
 * @param paymentReference - Unique PAY-YYYYMMDD-NNNNN
 * @param method - Payment method
 * @param status - Payment status
 * @param amount - Payment amount
 * @param paidAt - When payment was completed (null if not COMPLETED)
 */
public record PaymentSummaryResponse(
    UUID id,
    String paymentReference,
    PaymentMethod method,
    PaymentStatus status,
    BigDecimal amount,
    LocalDateTime paidAt
) {}
