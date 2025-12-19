package com.hustle.clinic.modules.insurance.exception;

import java.util.UUID;

/**
 * Thrown when insurance coverage is not found
 */
public class InsuranceCoverageNotFoundException extends RuntimeException {
    public InsuranceCoverageNotFoundException(UUID serviceCatalogId) {
        super("No insurance coverage found for service catalog: " + serviceCatalogId);
    }

    public InsuranceCoverageNotFoundException(UUID policyId, UUID serviceCatalogId) {
        super(String.format(
            "No coverage found for service catalog %s in policy %s",
            serviceCatalogId,
            policyId
        ));
    }

    public InsuranceCoverageNotFoundException(String message) {
        super(message);
    }
}
