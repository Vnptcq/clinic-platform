package com.hustle.clinic.modules.accounting.exceptions;

/**
 * Unbalanced Ledger Exception - Phase 6.1 General Ledger
 * 
 * Thrown when total debits != total credits in a transaction
 * 
 * CRITICAL: This should NEVER happen if service validation is working
 * Double-entry accounting REQUIRES debit == credit
 */
public class UnbalancedLedgerException extends RuntimeException {
    
    public UnbalancedLedgerException(String message) {
        super(message);
    }
}
