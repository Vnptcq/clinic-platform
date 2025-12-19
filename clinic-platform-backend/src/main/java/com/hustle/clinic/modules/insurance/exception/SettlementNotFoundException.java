package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when settlement is not found
 */
public class SettlementNotFoundException extends RuntimeException {
    public SettlementNotFoundException(UUID settlementId) {
        super("Settlement not found: " + settlementId);
    }
    
    public SettlementNotFoundException(String message) {
        super(message);
    }
}
