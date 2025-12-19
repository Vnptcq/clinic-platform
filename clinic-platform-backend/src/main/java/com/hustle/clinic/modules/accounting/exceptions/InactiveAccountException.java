package com.hustle.clinic.modules.accounting.exceptions;

/**
 * Inactive Account Exception - Phase 6.1 General Ledger
 * 
 * Thrown when attempting to use an inactive account
 * 
 * Inactive accounts:
 * - Cannot be used in new transactions
 * - Existing entries remain valid
 * - Typically used to prevent further use of deprecated accounts
 */
public class InactiveAccountException extends RuntimeException {
    
    public InactiveAccountException(String message) {
        super(message);
    }
}
