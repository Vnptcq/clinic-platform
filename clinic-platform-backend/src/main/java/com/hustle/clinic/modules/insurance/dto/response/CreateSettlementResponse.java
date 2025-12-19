package com.hustle.clinic.modules.insurance.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.SettlementStatus;

/**
 * Create Settlement Response DTO - Phase 5.4 Insurance Reconciliation
 * 
 * Returned when a new settlement is created for an approved claim
 * 
 * @param id - Settlement UUID
 * @param clinicId - Clinic UUID
 * @param insuranceClaimId - Claim UUID
 * @param expectedAmount - Amount from claim
 * @param receivedAmount - Initially 0
 * @param differenceAmount - Initially -expectedAmount
 * @param status - Initially PENDING
 * @param createdAt - Creation timestamp
 */
public record CreateSettlementResponse(
    UUID id,
    UUID clinicId,
    UUID insuranceClaimId,
    BigDecimal expectedAmount,
    BigDecimal receivedAmount,
    BigDecimal differenceAmount,
    SettlementStatus status,
    Instant createdAt
) {}
