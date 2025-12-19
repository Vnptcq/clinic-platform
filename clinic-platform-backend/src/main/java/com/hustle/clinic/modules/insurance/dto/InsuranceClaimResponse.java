package com.hustle.clinic.modules.insurance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;

/**
 * Insurance Claim response DTO - Phase 5.3 Insurance Core
 * 
 * CRITICAL: All amounts are SNAPSHOTS (immutable)
 * 
 * @param id - Claim UUID
 * @param clinicId - Clinic UUID
 * @param invoiceId - Invoice UUID
 * @param policyId - Policy UUID
 * @param status - DRAFT, SUBMITTED, APPROVED, REJECTED, or PAID
 * @param totalInvoiceAmount - Snapshot from Invoice.totalAmount
 * @param insuranceAmount - Amount insurance will pay
 * @param patientPayAmount - Amount patient must pay
 * @param submittedAt - When claim was submitted
 * @param approvedAt - When claim was approved
 * @param approvedBy - Staff who approved
 * @param rejectedReason - Why claim was rejected
 * @param items - List of claim items with coverage details
 * @param createdAt - Creation timestamp
 * @param updatedAt - Last update timestamp
 */
public record InsuranceClaimResponse(
    UUID id,
    UUID clinicId,
    UUID invoiceId,
    UUID policyId,
    InsuranceClaimStatus status,
    BigDecimal totalInvoiceAmount,
    BigDecimal insuranceAmount,
    BigDecimal patientPayAmount,
    LocalDateTime submittedAt,
    LocalDateTime approvedAt,
    UUID approvedBy,
    String rejectedReason,
    List<InsuranceClaimItemResponse> items,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
