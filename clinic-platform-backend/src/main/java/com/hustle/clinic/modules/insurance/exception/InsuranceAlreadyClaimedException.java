package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when invoice already has an insurance claim
 * 
 * ONE claim per invoice - cannot create duplicate claims
 */
public class InsuranceAlreadyClaimedException extends RuntimeException {
    public InsuranceAlreadyClaimedException(UUID invoiceId) {
        super(String.format(
            "Invoice %s already has an insurance claim. Only one claim per invoice is allowed.",
            invoiceId
        ));
    }

    public InsuranceAlreadyClaimedException(UUID invoiceId, UUID existingClaimId) {
        super(String.format(
            "Invoice %s already has insurance claim %s. Cannot create duplicate claim.",
            invoiceId,
            existingClaimId
        ));
    }
}
