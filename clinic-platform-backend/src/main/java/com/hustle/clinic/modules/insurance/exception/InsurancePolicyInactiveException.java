package com.hustle.clinic.modules.insurance.exception;

import java.time.LocalDate;
import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.InsurancePolicyStatus;

/**
 * Thrown when attempting to use inactive or expired insurance policy
 */
public class InsurancePolicyInactiveException extends RuntimeException {
    public InsurancePolicyInactiveException(UUID policyId, InsurancePolicyStatus status) {
        super(String.format(
            "Insurance policy %s is not active. Current status: %s. Only ACTIVE policies can be used for claims.",
            policyId,
            status
        ));
    }

    public InsurancePolicyInactiveException(UUID policyId, LocalDate validFrom, LocalDate validTo) {
        super(String.format(
            "Insurance policy %s is not within validity period. Valid from %s to %s.",
            policyId,
            validFrom,
            validTo
        ));
    }

    public InsurancePolicyInactiveException(String message) {
        super(message);
    }
}
