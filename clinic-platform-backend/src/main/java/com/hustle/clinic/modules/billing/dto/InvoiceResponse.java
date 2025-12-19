package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

/**
 * Full Invoice Response with all details
 * 
 * Includes:
 * - Invoice header information
 * - Status and workflow data
 * - All amount breakdowns (subtotal, tax, discount, insurance, total)
 * - List of invoice items
 * - Audit timestamps
 */
public record InvoiceResponse(
    UUID id,
    UUID clinicId,
    UUID patientId,
    UUID appointmentId,
    String invoiceNumber,
    InvoiceStatus status,
    BigDecimal subtotalAmount,
    BigDecimal taxAmount,
    BigDecimal discountAmount,
    BigDecimal insuranceCoveredAmount,
    BigDecimal totalAmount,
    LocalDateTime issuedAt,
    UUID issuedBy,
    String cancelledReason,
    List<InvoiceItemResponse> items,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    /**
     * Get patient amount to pay (after insurance)
     * This is the amount patient needs to pay
     */
    public BigDecimal getPatientAmount() {
        return totalAmount;
    }

    /**
     * Check if invoice has items
     */
    public boolean hasItems() {
        return items != null && !items.isEmpty();
    }

    /**
     * Get item count
     */
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }
}
