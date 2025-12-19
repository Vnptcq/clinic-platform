package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when insurance claim is not found
 */
public class InsuranceClaimNotFoundException extends RuntimeException {
    public InsuranceClaimNotFoundException(UUID claimId) {
        super("Insurance claim not found: " + claimId);
    }

    public InsuranceClaimNotFoundException(String message) {
        super(message);
    }
}
