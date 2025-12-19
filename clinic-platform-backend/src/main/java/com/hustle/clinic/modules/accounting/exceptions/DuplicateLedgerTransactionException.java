package com.hustle.clinic.modules.accounting.exceptions;

import com.hustle.clinic.modules.accounting.enums.LedgerEntrySourceType;

import java.util.UUID;

/**
 * Duplicate Ledger Transaction Exception - Phase 6.1 General Ledger
 * 
 * Thrown when attempting to create a transaction with duplicate (source_type, source_id)
 * 
 * UNIQUE constraint enforcement:
 * - One transaction per business event
 * - Prevents double-recording of invoices/payments/settlements
 */
public class DuplicateLedgerTransactionException extends RuntimeException {
    
    public DuplicateLedgerTransactionException(String message) {
        super(message);
    }
    
    public DuplicateLedgerTransactionException(LedgerEntrySourceType sourceType, UUID sourceId) {
        super(String.format(
            "Ledger transaction already exists for source_type=%s, source_id=%s",
            sourceType, sourceId
        ));
    }
}
