package com.hustle.clinic.modules.insurance.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Insurance Claim Item response DTO - Phase 5.3 Insurance Core
 * 
 * @param id - Claim item UUID
 * @param claimId - Parent claim UUID
 * @param invoiceItemId - Invoice item UUID
 * @param serviceCatalogId - Service catalog UUID
 * @param coveredAmount - Amount insurance covers for this item
 * @param coverageApplied - Description of coverage rule (e.g., "80% coverage, max 1M")
 */
public record InsuranceClaimItemResponse(
    UUID id,
    UUID claimId,
    UUID invoiceItemId,
    UUID serviceCatalogId,
    BigDecimal coveredAmount,
    String coverageApplied
) {}
