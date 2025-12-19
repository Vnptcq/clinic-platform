package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when attempting to create duplicate settlement for same claim
 * 
 * BUSINESS RULE: ONE settlement per claim (UNIQUE constraint)
 */
public class SettlementAlreadyExistsException extends RuntimeException {
    public SettlementAlreadyExistsException(UUID claimId) {
        super("Settlement already exists for claim: " + claimId);
    }
    
    public SettlementAlreadyExistsException(String message) {
        super(message);
    }
}
