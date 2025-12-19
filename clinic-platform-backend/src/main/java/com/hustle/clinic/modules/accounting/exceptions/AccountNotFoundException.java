package com.hustle.clinic.modules.accounting.exceptions;

/**
 * Account Not Found Exception - Phase 6.1 General Ledger
 * 
 * Thrown when attempting to use a non-existent account code
 * 
 * This indicates a configuration error:
 * - Account must exist in chart of accounts before use
 * - Check account master data
 */
public class AccountNotFoundException extends RuntimeException {
    
    public AccountNotFoundException(String message) {
        super(message);
    }
}
