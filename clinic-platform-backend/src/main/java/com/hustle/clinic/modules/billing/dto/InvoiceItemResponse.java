package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.modules.billing.enums.InvoiceItemSourceType;

/**
 * Response for InvoiceItem
 * 
 * Contains snapshot data from invoice creation:
 * - Source identification (type + ID)
 * - Description snapshot
 * - Quantity and unit price snapshot
 * - Calculated amount
 */
public record InvoiceItemResponse(
    UUID id,
    UUID invoiceId,
    InvoiceItemSourceType sourceType,
    UUID sourceId,
    String description,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal amount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
