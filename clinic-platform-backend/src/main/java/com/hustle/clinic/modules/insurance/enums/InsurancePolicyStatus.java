package com.hustle.clinic.modules.insurance.enums;

/**
 * Insurance Policy Status - Phase 5.3 Insurance Core
 * 
 * CRITICAL: Only ACTIVE policies can be used for claims
 * 
 * Lifecycle:
 * - ACTIVE: Policy is valid and can be used
 * - SUSPENDED: Temporarily disabled (can be reactivated)
 * - EXPIRED: Policy validity period ended (cannot be reactivated)
 */
public enum InsurancePolicyStatus {
    /**
     * Policy is active and can be used for claims
     * Required: current date within valid_from/valid_to range
     */
    ACTIVE,

    /**
     * Policy is temporarily suspended
     * Can be reactivated if still within validity period
     */
    SUSPENDED,

    /**
     * Policy has expired (past valid_to date)
     * Cannot be reactivated
     */
    EXPIRED;

    /**
     * Check if policy can be used for claims
     */
    public boolean canBeUsedForClaim() {
        return this == ACTIVE;
    }

    /**
     * Check if policy can be reactivated
     */
    public boolean canBeReactivated() {
        return this == SUSPENDED;
    }
}
