package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when insurance policy is not found
 */
public class InsurancePolicyNotFoundException extends RuntimeException {
    public InsurancePolicyNotFoundException(UUID policyId) {
        super("Insurance policy not found: " + policyId);
    }

    public InsurancePolicyNotFoundException(String policyNumber) {
        super("Insurance policy not found with number: " + policyNumber);
    }
}
