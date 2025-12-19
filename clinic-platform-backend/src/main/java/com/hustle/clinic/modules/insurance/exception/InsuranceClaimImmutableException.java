package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;

/**
 * Thrown when attempting to modify immutable insurance claim
 * 
 * Claims are IMMUTABLE after APPROVED, REJECTED, or PAID
 */
public class InsuranceClaimImmutableException extends RuntimeException {
    public InsuranceClaimImmutableException(UUID claimId, InsuranceClaimStatus status) {
        super(String.format(
            "Insurance claim %s is immutable. Current status: %s. Claims cannot be modified after approval or rejection.",
            claimId,
            status
        ));
    }

    public InsuranceClaimImmutableException(UUID claimId, InsuranceClaimStatus currentStatus, InsuranceClaimStatus attemptedStatus) {
        super(String.format(
            "Cannot transition claim %s from %s to %s. Claim is in final state and cannot be modified.",
            claimId,
            currentStatus,
            attemptedStatus
        ));
    }

    public InsuranceClaimImmutableException(String message) {
        super(message);
    }
}
