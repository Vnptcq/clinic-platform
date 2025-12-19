package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

/**
 * Invoice payment status summary
 * 
 * CRITICAL DTO for payment workflow:
 * - Shows invoice total (source of truth)
 * - Shows total paid from COMPLETED payments
 * - Shows remaining balance
 * - Shows current invoice status
 * 
 * Business rules:
 * - totalPaid = SUM(amount) WHERE status = COMPLETED
 * - remainingBalance = invoiceTotal - totalPaid
 * - Invoice status = PAID when remainingBalance = 0
 * - Invoice status = ISSUED when remainingBalance > 0
 * 
 * Use for:
 * - Payment UI to show remaining balance
 * - Prevent overpayment (validate amount <= remainingBalance)
 * - Display payment progress
 * - Audit and reporting
 * 
 * @param invoiceId - Invoice UUID
 * @param invoiceTotal - Total invoice amount (source of truth)
 * @param totalPaid - Sum of COMPLETED payments
 * @param remainingBalance - Amount still owed (invoiceTotal - totalPaid)
 * @param invoiceStatus - Current invoice status (ISSUED or PAID)
 */
public record InvoicePaymentStatusResponse(
    UUID invoiceId,
    BigDecimal invoiceTotal,
    BigDecimal totalPaid,
    BigDecimal remainingBalance,
    InvoiceStatus invoiceStatus
) {}
