package com.hustle.clinic.modules.insurance.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Insurance Receivable Summary DTO - Phase 5.4 Insurance Reconciliation
 * 
 * READ-ONLY: Summary of outstanding insurance receivables for a clinic
 * 
 * Used for financial reporting and aging analysis
 * 
 * @param clinicId - Clinic UUID
 * @param totalExpected - Sum of all expectedAmount (all PENDING settlements)
 * @param totalReceived - Sum of all receivedAmount (all PENDING settlements)
 * @param outstandingAmount - totalExpected - totalReceived
 * @param aging0to30Days - Outstanding amount for claims 0-30 days old
 * @param aging31to60Days - Outstanding amount for claims 31-60 days old
 * @param aging61to90Days - Outstanding amount for claims 61-90 days old
 * @param agingOver90Days - Outstanding amount for claims > 90 days old
 * @param pendingCount - Number of PENDING settlements
 */
public record InsuranceReceivableSummary(
    UUID clinicId,
    BigDecimal totalExpected,
    BigDecimal totalReceived,
    BigDecimal outstandingAmount,
    BigDecimal aging0to30Days,
    BigDecimal aging31to60Days,
    BigDecimal aging61to90Days,
    BigDecimal agingOver90Days,
    long pendingCount
) {}
