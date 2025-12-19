package com.hustle.clinic.modules.accounting.dto.response;

import com.hustle.clinic.modules.accounting.enums.LedgerEntrySourceType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Ledger Transaction Response DTO - Phase 6.1 General Ledger
 * 
 * Represents a complete double-entry transaction with all its entries
 * 
 * Balance Guarantee:
 * - SUM(entries where debitAmount != null) == SUM(entries where creditAmount != null)
 * - Enforced by service layer before persistence
 */
public record LedgerTransactionResponse(
    UUID id,
    LedgerEntrySourceType sourceType,
    UUID sourceId,
    String description,
    Instant transactionDate,
    List<LedgerEntryResponse> entries,
    Instant createdAt
) {
    /**
     * Get total debits
     */
    public java.math.BigDecimal getTotalDebits() {
        return entries.stream()
            .filter(LedgerEntryResponse::isDebit)
            .map(LedgerEntryResponse::debitAmount)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
    
    /**
     * Get total credits
     */
    public java.math.BigDecimal getTotalCredits() {
        return entries.stream()
            .filter(LedgerEntryResponse::isCredit)
            .map(LedgerEntryResponse::creditAmount)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
    
    /**
     * Verify balance (should always be true for persisted transactions)
     */
    public boolean isBalanced() {
        return getTotalDebits().compareTo(getTotalCredits()) == 0;
    }
}
