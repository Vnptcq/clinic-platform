package com.hustle.clinic.modules.insurance.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.SettlementStatus;

/**
 * Settlement Response DTO - Phase 5.4 Insurance Reconciliation
 * 
 * Complete settlement information including:
 * - Expected vs received amounts
 * - Difference and status
 * - Reconciliation timestamp and staff
 * - All transactions
 * 
 * @param id - Settlement UUID
 * @param clinicId - Clinic UUID
 * @param insuranceClaimId - Claim UUID
 * @param expectedAmount - Amount approved in claim
 * @param receivedAmount - Sum of all transactions
 * @param differenceAmount - received - expected
 * @param status - PENDING, MATCHED, SHORT_PAID, OVER_PAID
 * @param reconciledAt - When settlement was finalized
 * @param reconciledBy - Staff who reconciled
 * @param transactions - List of all payment transactions
 * @param createdAt - Creation timestamp
 * @param updatedAt - Last update timestamp
 */
public record SettlementResponse(
    UUID id,
    UUID clinicId,
    UUID insuranceClaimId,
    BigDecimal expectedAmount,
    BigDecimal receivedAmount,
    BigDecimal differenceAmount,
    SettlementStatus status,
    Instant reconciledAt,
    UUID reconciledBy,
    List<SettlementTransactionResponse> transactions,
    Instant createdAt,
    Instant updatedAt
) {}
