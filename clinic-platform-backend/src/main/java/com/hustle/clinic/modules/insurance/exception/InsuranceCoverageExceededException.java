package com.hustle.clinic.modules.insurance.exception;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Thrown when coverage amount exceeds limits
 */
public class InsuranceCoverageExceededException extends RuntimeException {
    public InsuranceCoverageExceededException(
        UUID serviceCatalogId,
        BigDecimal requestedAmount,
        BigDecimal maxAmount
    ) {
        super(String.format(
            "Coverage for service %s exceeds maximum. Requested: %s, Maximum: %s",
            serviceCatalogId,
            requestedAmount,
            maxAmount
        ));
    }

    public InsuranceCoverageExceededException(String message) {
        super(message);
    }
}
