package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

/**
 * Summary Invoice Response (without items)
 * 
 * Used for list views and summaries where item details are not needed
 * Lighter payload for performance
 */
public record InvoiceSummaryResponse(
    UUID id,
    UUID clinicId,
    UUID patientId,
    UUID appointmentId,
    String invoiceNumber,
    InvoiceStatus status,
    BigDecimal totalAmount,
    LocalDateTime issuedAt,
    LocalDateTime createdAt
) {
}
