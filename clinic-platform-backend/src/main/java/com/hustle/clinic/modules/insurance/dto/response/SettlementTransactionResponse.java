package com.hustle.clinic.modules.insurance.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Settlement Transaction Response DTO - Phase 5.4 Insurance Reconciliation
 * 
 * Represents a single payment receipt from insurance
 * 
 * @param id - Transaction UUID
 * @param settlementId - Parent settlement UUID
 * @param amount - Money received
 * @param receivedDate - Accounting date of receipt
 * @param referenceNumber - Bank/insurance reference
 * @param notes - Optional additional info
 * @param createdAt - When transaction was recorded
 */
public record SettlementTransactionResponse(
    UUID id,
    UUID settlementId,
    BigDecimal amount,
    LocalDate receivedDate,
    String referenceNumber,
    String notes,
    Instant createdAt
) {}
