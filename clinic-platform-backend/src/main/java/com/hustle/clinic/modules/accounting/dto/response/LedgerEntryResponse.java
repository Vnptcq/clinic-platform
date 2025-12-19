package com.hustle.clinic.modules.accounting.dto.response;

import java.math.BigDecimal;

/**
 * Ledger Entry Response DTO - Phase 6.1 General Ledger
 * 
 * Represents one debit or credit line in a transaction
 * 
 * XOR Rule: Exactly ONE of debitAmount OR creditAmount is non-null
 */
public record LedgerEntryResponse(
    String accountCode,
    String accountName,
    BigDecimal debitAmount,   // NULL if credit
    BigDecimal creditAmount   // NULL if debit
) {
    /**
     * Check if this is a debit entry
     */
    public boolean isDebit() {
        return debitAmount != null && creditAmount == null;
    }
    
    /**
     * Check if this is a credit entry
     */
    public boolean isCredit() {
        return creditAmount != null && debitAmount == null;
    }
    
    /**
     * Get the amount (debit or credit)
     */
    public BigDecimal getAmount() {
        return isDebit() ? debitAmount : creditAmount;
    }
}
