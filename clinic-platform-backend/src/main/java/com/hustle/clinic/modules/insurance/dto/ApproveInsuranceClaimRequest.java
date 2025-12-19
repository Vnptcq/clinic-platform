package com.hustle.clinic.modules.insurance.dto;

/**
 * Request to approve insurance claim - Phase 5.3 Insurance Core
 * 
 * CRITICAL: Transitions SUBMITTED → APPROVED
 * - Sets approved_at and approved_by
 * - Updates Invoice.insurance_amount and patient_pay_amount
 * - Claim becomes IMMUTABLE
 * 
 * No additional data required
 */
public record ApproveInsuranceClaimRequest() {
    // Empty record - approval requires no additional data
    // approved_by will come from X-User-ID header
}
