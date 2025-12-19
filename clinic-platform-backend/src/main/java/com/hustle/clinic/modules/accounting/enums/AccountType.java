package com.hustle.clinic.modules.accounting.enums;

/**
 * Account Type Enum - Phase 6.1 General Ledger
 * 
 * Standard accounting account types following GAAP principles
 * 
 * Balance Rules:
 * - ASSET: Debit increases, Credit decreases
 * - LIABILITY: Credit increases, Debit decreases
 * - EQUITY: Credit increases, Debit decreases
 * - REVENUE: Credit increases, Debit decreases
 * - EXPENSE: Debit increases, Credit decreases
 */
public enum AccountType {
    /**
     * ASSET - Resources owned by the clinic
     * Examples: Cash, Accounts Receivable, Equipment
     * Normal balance: DEBIT
     */
    ASSET,
    
    /**
     * LIABILITY - Obligations owed by the clinic
     * Examples: Accounts Payable, Loans, Accrued Expenses
     * Normal balance: CREDIT
     */
    LIABILITY,
    
    /**
     * EQUITY - Owner's stake in the clinic
     * Examples: Capital, Retained Earnings
     * Normal balance: CREDIT
     */
    EQUITY,
    
    /**
     * REVENUE - Income earned from operations
     * Examples: Service Revenue, Insurance Revenue
     * Normal balance: CREDIT
     */
    REVENUE,
    
    /**
     * EXPENSE - Costs incurred in operations
     * Examples: Salaries, Supplies, Utilities
     * Normal balance: DEBIT
     */
    EXPENSE;
    
    /**
     * Check if this account type has a normal debit balance
     */
    public boolean isDebitNormal() {
        return this == ASSET || this == EXPENSE;
    }
    
    /**
     * Check if this account type has a normal credit balance
     */
    public boolean isCreditNormal() {
        return this == LIABILITY || this == EQUITY || this == REVENUE;
    }
}
