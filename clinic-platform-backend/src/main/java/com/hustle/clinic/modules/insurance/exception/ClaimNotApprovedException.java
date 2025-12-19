package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when attempting to create settlement for non-approved claim
 * 
 * BUSINESS RULE: Only APPROVED claims can have settlements
 */
public class ClaimNotApprovedException extends RuntimeException {
    public ClaimNotApprovedException(UUID claimId) {
        super("Claim must be APPROVED before creating settlement: " + claimId);
    }
    
    public ClaimNotApprovedException(String message) {
        super(message);
    }
}
