package com.hustle.clinic.modules.insurance.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hustle.clinic.modules.insurance.dto.request.CreateSettlementTransactionRequest;
import com.hustle.clinic.modules.insurance.dto.response.CreateSettlementResponse;
import com.hustle.clinic.modules.insurance.dto.response.InsuranceReceivableSummary;
import com.hustle.clinic.modules.insurance.dto.response.SettlementResponse;
import com.hustle.clinic.modules.insurance.service.InsuranceSettlementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST Controller for Insurance Settlement - Phase 5.4 Insurance Reconciliation
 * 
 * API Endpoints:
 * - POST /api/insurance/settlements/claims/{claimId} - Create settlement for APPROVED claim
 * - POST /api/insurance/settlements/{id}/transactions - Record money received from BHYT
 * - GET /api/insurance/settlements/{id} - Get settlement by ID
 * - GET /api/insurance/settlements/claims/{claimId} - Get settlement by claim ID
 * - GET /api/insurance/receivables/summary - Get receivables aging summary
 */
@RestController
@RequestMapping("/api/insurance")
@RequiredArgsConstructor
@Validated
public class InsuranceSettlementController {
    
    private final InsuranceSettlementService settlementService;
    
    /**
     * Create settlement for APPROVED claim
     * 
     * @param clinicId The clinic ID (from header)
     * @param claimId The insurance claim ID
     * @return Settlement created with expectedAmount = insuranceAmount
     */
    @PostMapping("/settlements/claims/{claimId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateSettlementResponse createSettlement(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID claimId
    ) {
        return settlementService.createSettlement(clinicId, claimId);
    }
    
    /**
     * Record transaction (money received from BHYT)
     * 
     * CRITICAL: Auto-reconciles when receivedAmount == expectedAmount
     * 
     * @param clinicId The clinic ID (from header)
     * @param userId The user ID who recorded this transaction (from header)
     * @param settlementId The settlement ID
     * @param request Transaction details (amount, receivedDate, referenceNumber, notes)
     * @return Updated settlement with new transaction
     */
    @PostMapping("/settlements/{settlementId}/transactions")
    public SettlementResponse recordTransaction(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID userId,
        @PathVariable UUID settlementId,
        @Valid @RequestBody CreateSettlementTransactionRequest request
    ) {
        return settlementService.recordTransaction(clinicId, settlementId, request, userId);
    }
    
    /**
     * Get settlement by ID
     */
    @GetMapping("/settlements/{settlementId}")
    public SettlementResponse getSettlement(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID settlementId
    ) {
        return settlementService.getSettlement(clinicId, settlementId);
    }
    
    /**
     * Get settlement by claim ID
     */
    @GetMapping("/settlements/claims/{claimId}")
    public SettlementResponse getSettlementByClaim(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID claimId
    ) {
        return settlementService.getSettlementByClaim(clinicId, claimId);
    }
    
    /**
     * Get receivables summary with aging analysis
     * 
     * Aging buckets:
     * - 0-30 days
     * - 31-60 days
     * - 61-90 days
     * - Over 90 days
     */
    @GetMapping("/receivables/summary")
    public InsuranceReceivableSummary getReceivableSummary(
        @RequestHeader("X-Clinic-Id") UUID clinicId
    ) {
        return settlementService.getReceivableSummary(clinicId);
    }
}
