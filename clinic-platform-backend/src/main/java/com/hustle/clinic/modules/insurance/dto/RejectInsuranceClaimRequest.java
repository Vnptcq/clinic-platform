package com.hustle.clinic.modules.insurance.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to reject insurance claim - Phase 5.3 Insurance Core
 * 
 * Transitions: SUBMITTED → REJECTED
 * - Claim becomes IMMUTABLE
 * - Invoice remains unchanged
 * 
 * @param rejectedReason - Why claim was rejected (REQUIRED)
 */
public record RejectInsuranceClaimRequest(
    @NotBlank(message = "Rejected reason is required")
    String rejectedReason
) {}
