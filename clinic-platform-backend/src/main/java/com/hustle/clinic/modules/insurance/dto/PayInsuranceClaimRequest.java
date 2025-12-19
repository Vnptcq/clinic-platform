package com.hustle.clinic.modules.insurance.dto;

/**
 * Request to pay insurance claim - Phase 5.3 Insurance Core
 * 
 * CRITICAL workflow:
 * 1. Validates claim is APPROVED
 * 2. Creates InsurancePayment (PENDING)
 * 3. Creates Payment(method=INSURANCE) via PaymentService
 * 4. Completes Payment → Invoice balance updated
 * 5. If patient_pay = 0 → Invoice → PAID
 * 
 * No additional data required
 */
public record PayInsuranceClaimRequest() {
    // Empty record - payment creation handled by service
}
