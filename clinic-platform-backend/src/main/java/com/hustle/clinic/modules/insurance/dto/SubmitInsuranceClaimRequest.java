package com.hustle.clinic.modules.insurance.dto;

/**
 * Request to submit insurance claim - Phase 5.3 Insurance Core
 * 
 * Transitions: DRAFT → SUBMITTED
 * 
 * No additional data required - claim already contains all info
 */
public record SubmitInsuranceClaimRequest() {
    // Empty record - submission requires no additional data
}
