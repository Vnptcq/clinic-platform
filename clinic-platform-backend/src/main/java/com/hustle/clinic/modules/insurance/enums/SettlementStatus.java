package com.hustle.clinic.modules.insurance.enums;

/**
 * Settlement Status Enum - Phase 5.4 Insurance Reconciliation
 * 
 * CRITICAL: Settlement status represents the ACTUAL money reconciliation state
 * 
 * Status Flow:
 * - PENDING: Waiting for insurance payment(s)
 * - MATCHED: Received exactly what was expected
 * - SHORT_PAID: Received less than expected (patient still owes)
 * - OVER_PAID: Received more than expected (insurance credit)
 * 
 * IMMUTABILITY RULE:
 * - Once settlement is MATCHED, SHORT_PAID, or OVER_PAID → IMMUTABLE
 * - Any adjustment requires creating a NEW settlement
 */
public enum SettlementStatus {
    /**
     * PENDING: Waiting for insurance money
     * - receivedAmount < expectedAmount
     * - Still accepting transactions
     */
    PENDING,
    
    /**
     * MATCHED: Received exactly expected amount
     * - receivedAmount == expectedAmount
     * - Settlement is RECONCILED and IMMUTABLE
     */
    MATCHED,
    
    /**
     * SHORT_PAID: Received less than expected
     * - receivedAmount < expectedAmount
     * - Difference must be handled manually (patient owes)
     * - Settlement is RECONCILED and IMMUTABLE
     */
    SHORT_PAID,
    
    /**
     * OVER_PAID: Received more than expected
     * - receivedAmount > expectedAmount
     * - Difference is insurance credit (future offset)
     * - Settlement is RECONCILED and IMMUTABLE
     */
    OVER_PAID;
    
    /**
     * Check if settlement is reconciled (final state)
     * @return true if MATCHED, SHORT_PAID, or OVER_PAID
     */
    public boolean isReconciled() {
        return this != PENDING;
    }
    
    /**
     * Check if settlement can accept new transactions
     * @return true if PENDING
     */
    public boolean canAcceptTransaction() {
        return this == PENDING;
    }
}
