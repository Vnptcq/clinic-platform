package com.hustle.clinic.modules.insurance.enums;

/**
 * Insurance Coverage Type - Phase 5.3 Insurance Core
 * 
 * Defines how insurance coverage is calculated for a service
 * 
 * PERCENTAGE: Coverage calculated as % of service price
 * FIXED_AMOUNT: Fixed amount covered regardless of service price
 */
public enum InsuranceCoverageType {
    /**
     * Percentage-based coverage
     * Example: 80% coverage on service price of 100,000 = 80,000 covered
     * 
     * Coverage value represents percentage (0-100)
     */
    PERCENTAGE,

    /**
     * Fixed amount coverage
     * Example: Fixed 50,000 coverage regardless of service price
     * 
     * Coverage value represents fixed amount
     */
    FIXED_AMOUNT;

    /**
     * Check if this is percentage-based coverage
     */
    public boolean isPercentage() {
        return this == PERCENTAGE;
    }

    /**
     * Check if this is fixed amount coverage
     */
    public boolean isFixedAmount() {
        return this == FIXED_AMOUNT;
    }
}
