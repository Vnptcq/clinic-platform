package com.hustle.clinic.modules.accounting.enums;

/**
 * Ledger Entry Source Type Enum - Phase 6.1 General Ledger
 * 
 * CRITICAL: Identifies which business entity triggered the ledger transaction
 * 
 * Usage:
 * - Ledger records FACTS from business events
 * - Ledger NEVER modifies source entities
 * - One-way flow: Business Event → Ledger Entry
 * 
 * UNIQUE constraint: (source_type, source_id) in ledger_transactions table
 */
public enum LedgerEntrySourceType {
    /**
     * INVOICE - Invoice issued
     * Source: Invoice (status = ISSUED)
     * Journal: DR Accounts Receivable, CR Revenue
     */
    INVOICE,
    
    /**
     * PAYMENT - Payment completed
     * Source: Payment (status = COMPLETED)
     * Journal: DR Cash/Bank, CR Accounts Receivable
     */
    PAYMENT,
    
    /**
     * INSURANCE_SETTLEMENT - Insurance settlement reconciled
     * Source: InsuranceSettlement (status = MATCHED/SHORT_PAID/OVER_PAID)
     * Journal: DR Insurance Cash, CR Insurance AR
     */
    INSURANCE_SETTLEMENT,
    
    /**
     * WRITE_OFF - Reserved for Phase 6.3
     * Source: Bad debt or discount adjustment
     * NOT IMPLEMENTED in Phase 6.1
     */
    WRITE_OFF;
    
    /**
     * Check if this source type is implemented in Phase 6.1
     */
    public boolean isImplemented() {
        return this != WRITE_OFF;
    }
}
