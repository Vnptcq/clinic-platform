package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when attempting to modify a reconciled settlement
 * 
 * CRITICAL: Once settlement is MATCHED, SHORT_PAID, or OVER_PAID → IMMUTABLE
 */
public class SettlementAlreadyReconciledException extends RuntimeException {
    public SettlementAlreadyReconciledException(UUID settlementId) {
        super("Settlement already reconciled and cannot be modified: " + settlementId);
    }
    
    public SettlementAlreadyReconciledException(String message) {
        super(message);
    }
}
