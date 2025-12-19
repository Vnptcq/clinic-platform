package com.hustle.clinic.modules.insurance.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

/**
 * Request to create insurance claim - Phase 5.3 Insurance Core
 * 
 * CRITICAL: Creates claim in DRAFT status
 * - Validates invoice is ISSUED (not PAID)
 * - Validates invoice doesn't already have claim
 * - Validates policy is ACTIVE and valid
 * - Calculates insurance and patient pay amounts
 * 
 * @param invoiceId - Invoice to create claim for
 * @param policyId - Insurance policy to use
 */
public record CreateInsuranceClaimRequest(
    @NotNull(message = "Invoice ID is required")
    UUID invoiceId,

    @NotNull(message = "Policy ID is required")
    UUID policyId
) {}
