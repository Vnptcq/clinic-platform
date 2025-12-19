package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.PaymentMethod;
import com.hustle.clinic.modules.billing.enums.PaymentStatus;

/**
 * Full payment details response
 * 
 * Returns complete payment information including:
 * - Payment identity (id, reference)
 * - Financial details (amount, method, status)
 * - Timestamps (created, updated, paid)
 * - Audit trail (received_by, failure_reason, notes)
 * 
 * Use for:
 * - Payment detail page
 * - Payment receipt
 * - Audit reports
 * 
 * @param id - Payment UUID
 * @param clinicId - Clinic UUID
 * @param invoiceId - Invoice UUID
 * @param paymentReference - Unique PAY-YYYYMMDD-NNNNN
 * @param method - Payment method (CASH, BANK_TRANSFER, etc.)
 * @param status - Payment status (PENDING, COMPLETED, FAILED, CANCELLED)
 * @param amount - Payment amount (snapshot, immutable when COMPLETED)
 * @param paidAt - When payment was completed (null if not COMPLETED)
 * @param receivedBy - Staff who received payment (UUID)
 * @param failureReason - Why payment failed (null if not FAILED)
 * @param notes - Additional notes
 * @param createdAt - When payment was created
 * @param updatedAt - Last modification time
 */
public record PaymentResponse(
    UUID id,
    UUID clinicId,
    UUID invoiceId,
    String paymentReference,
    PaymentMethod method,
    PaymentStatus status,
    BigDecimal amount,
    LocalDateTime paidAt,
    UUID receivedBy,
    String failureReason,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
