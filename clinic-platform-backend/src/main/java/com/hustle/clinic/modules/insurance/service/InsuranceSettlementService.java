package com.hustle.clinic.modules.insurance.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.modules.insurance.dto.request.CreateSettlementTransactionRequest;
import com.hustle.clinic.modules.insurance.dto.response.CreateSettlementResponse;
import com.hustle.clinic.modules.insurance.dto.response.InsuranceReceivableSummary;
import com.hustle.clinic.modules.insurance.dto.response.SettlementResponse;
import com.hustle.clinic.modules.insurance.dto.response.SettlementTransactionResponse;
import com.hustle.clinic.modules.insurance.entity.InsuranceClaim;
import com.hustle.clinic.modules.insurance.entity.InsuranceSettlement;
import com.hustle.clinic.modules.insurance.entity.InsuranceSettlementTransaction;
import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;
import com.hustle.clinic.modules.insurance.enums.SettlementStatus;
import com.hustle.clinic.modules.insurance.exception.ClaimNotApprovedException;
import com.hustle.clinic.modules.insurance.exception.InsuranceClaimNotFoundException;
import com.hustle.clinic.modules.insurance.exception.SettlementAlreadyExistsException;
import com.hustle.clinic.modules.insurance.exception.SettlementAlreadyReconciledException;
import com.hustle.clinic.modules.insurance.exception.SettlementNotFoundException;
import com.hustle.clinic.modules.insurance.repository.InsuranceClaimRepository;
import com.hustle.clinic.modules.insurance.repository.InsuranceSettlementRepository;
import com.hustle.clinic.modules.insurance.repository.InsuranceSettlementTransactionRepository;

import lombok.RequiredArgsConstructor;

/**
 * Service for Insurance Settlement - Phase 5.4 Insurance Reconciliation
 * 
 * CRITICAL RULES:
 * - Settlement tracks ACTUAL money received vs APPROVED claim amounts
 * - ONE settlement per claim (UNIQUE constraint)
 * - Settlements become IMMUTABLE after reconciliation
 * - Does NOT modify Invoice, Payment, InsuranceClaim, or InsurancePayment
 * - Multi-payment support: BHYT can pay in installments
 */
@Service
@RequiredArgsConstructor
public class InsuranceSettlementService {
    
    private final InsuranceSettlementRepository settlementRepository;
    private final InsuranceSettlementTransactionRepository transactionRepository;
    private final InsuranceClaimRepository claimRepository;
    
    /**
     * Create settlement for APPROVED claim
     * 
     * @param clinicId The clinic ID (multi-tenant)
     * @param claimId The insurance claim ID
     * @return Settlement created with expectedAmount = insuranceAmount
     * @throws ClaimNotFoundException if claim not found
     * @throws ClaimNotApprovedException if claim not APPROVED
     * @throws SettlementAlreadyExistsException if settlement already exists
     */
    @Transactional
    public CreateSettlementResponse createSettlement(UUID clinicId, UUID claimId) {
        // Verify claim exists and is APPROVED
        InsuranceClaim claim = claimRepository.findByIdAndClinicId(claimId, clinicId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException(claimId));
        
        if (claim.getStatus() != InsuranceClaimStatus.APPROVED) {
            throw new ClaimNotApprovedException("Claim " + claimId + " is " + claim.getStatus() + ", must be APPROVED before creating settlement");
        }
        
        // Check for duplicate settlement
        if (settlementRepository.existsByInsuranceClaimId(claimId)) {
            throw new SettlementAlreadyExistsException(claimId);
        }
        
        // Create settlement with expectedAmount from claim
        InsuranceSettlement settlement = new InsuranceSettlement();
        settlement.setClinicId(clinicId);
        settlement.setInsuranceClaimId(claimId);
        settlement.setExpectedAmount(claim.getInsuranceAmount());
        settlement.setReceivedAmount(BigDecimal.ZERO);
        settlement.updateDifference(); // Sets differenceAmount
        settlement.setStatus(settlement.determineStatus()); // Sets PENDING
        
        settlement = settlementRepository.save(settlement);
        
        return new CreateSettlementResponse(
            settlement.getId(),
            settlement.getClinicId(),
            settlement.getInsuranceClaimId(),
            settlement.getExpectedAmount(),
            settlement.getReceivedAmount(),
            settlement.getDifferenceAmount(),
            settlement.getStatus(),
            settlement.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()
        );
    }
    
    /**
     * Record transaction (money received from BHYT)
     * 
     * CRITICAL: Auto-reconciles when receivedAmount == expectedAmount
     * 
     * @param clinicId The clinic ID (multi-tenant)
     * @param settlementId The settlement ID
     * @param request Transaction details
     * @param recordedBy User ID who recorded this transaction
     * @return Updated settlement with new transaction
     * @throws SettlementNotFoundException if settlement not found
     * @throws SettlementAlreadyReconciledException if settlement already reconciled
     */
    @Transactional
    public SettlementResponse recordTransaction(
        UUID clinicId,
        UUID settlementId,
        CreateSettlementTransactionRequest request,
        UUID recordedBy
    ) {
        // Find settlement
        InsuranceSettlement settlement = settlementRepository.findByIdAndClinicId(settlementId, clinicId)
            .orElseThrow(() -> new SettlementNotFoundException(settlementId));
        
        // Check if settlement can accept transactions
        if (!settlement.canAcceptTransaction()) {
            throw new SettlementAlreadyReconciledException("Settlement " + settlementId + " is " + settlement.getStatus() + " and cannot be modified");
        }
        
        // Create transaction
        InsuranceSettlementTransaction transaction = new InsuranceSettlementTransaction();
        transaction.setSettlementId(settlementId);
        transaction.setAmount(request.amount());
        transaction.setReceivedDate(request.receivedDate());
        transaction.setReferenceNumber(request.referenceNumber());
        transaction.setNotes(request.notes());
        transaction = transactionRepository.save(transaction);
        
        // Update settlement receivedAmount
        BigDecimal totalReceived = transactionRepository.calculateTotalReceivedAmount(settlementId);
        settlement.setReceivedAmount(totalReceived);
        settlement.updateDifference();
        
        // Determine status (auto-reconcile if MATCHED)
        SettlementStatus newStatus = settlement.determineStatus();
        SettlementStatus oldStatus = settlement.getStatus();
        settlement.setStatus(newStatus);
        
        // If status changed to reconciled (MATCHED/SHORT_PAID/OVER_PAID), set reconciliation metadata
        if (!oldStatus.isReconciled() && newStatus.isReconciled()) {
            settlement.setReconciledAt(Instant.now());
            settlement.setReconciledBy(recordedBy);
        }
        
        settlement = settlementRepository.save(settlement);
        
        // Return complete response
        return buildSettlementResponse(settlement);
    }
    
    /**
     * Get settlement by ID
     */
    @Transactional(readOnly = true)
    public SettlementResponse getSettlement(UUID clinicId, UUID settlementId) {
        InsuranceSettlement settlement = settlementRepository.findByIdAndClinicId(settlementId, clinicId)
            .orElseThrow(() -> new SettlementNotFoundException(settlementId));
        return buildSettlementResponse(settlement);
    }
    
    /**
     * Get settlement by claim ID
     */
    @Transactional(readOnly = true)
    public SettlementResponse getSettlementByClaim(UUID clinicId, UUID claimId) {
        InsuranceSettlement settlement = settlementRepository.findByInsuranceClaimId(claimId)
            .orElseThrow(() -> new SettlementNotFoundException("Claim ID: " + claimId));
        
        // Verify clinic ownership
        if (!settlement.getClinicId().equals(clinicId)) {
            throw new SettlementNotFoundException("Claim ID: " + claimId);
        }
        
        return buildSettlementResponse(settlement);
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
    @Transactional(readOnly = true)
    public InsuranceReceivableSummary getReceivableSummary(UUID clinicId) {
        List<InsuranceSettlement> pendingSettlements = settlementRepository.findPendingByClinicId(clinicId);
        
        BigDecimal totalExpected = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;
        BigDecimal aging0to30 = BigDecimal.ZERO;
        BigDecimal aging31to60 = BigDecimal.ZERO;
        BigDecimal aging61to90 = BigDecimal.ZERO;
        BigDecimal agingOver90 = BigDecimal.ZERO;
        
        LocalDate today = LocalDate.now();
        
        for (InsuranceSettlement settlement : pendingSettlements) {
            totalExpected = totalExpected.add(settlement.getExpectedAmount());
            totalReceived = totalReceived.add(settlement.getReceivedAmount());
            
            BigDecimal outstanding = settlement.getExpectedAmount().subtract(settlement.getReceivedAmount());
            
            // Calculate aging
            LocalDate createdDate = settlement.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            long daysSinceCreated = ChronoUnit.DAYS.between(createdDate, today);
            
            if (daysSinceCreated <= 30) {
                aging0to30 = aging0to30.add(outstanding);
            } else if (daysSinceCreated <= 60) {
                aging31to60 = aging31to60.add(outstanding);
            } else if (daysSinceCreated <= 90) {
                aging61to90 = aging61to90.add(outstanding);
            } else {
                agingOver90 = agingOver90.add(outstanding);
            }
        }
        
        BigDecimal outstandingAmount = totalExpected.subtract(totalReceived);
        
        return new InsuranceReceivableSummary(
            clinicId,
            totalExpected,
            totalReceived,
            outstandingAmount,
            aging0to30,
            aging31to60,
            aging61to90,
            agingOver90,
            (long) pendingSettlements.size()
        );
    }
    
    /**
     * Build complete settlement response with transactions
     */
    private SettlementResponse buildSettlementResponse(InsuranceSettlement settlement) {
        List<InsuranceSettlementTransaction> transactions = 
            transactionRepository.findBySettlementIdOrderByReceivedDateAsc(settlement.getId());
        
        List<SettlementTransactionResponse> transactionResponses = transactions.stream()
            .map(t -> new SettlementTransactionResponse(
                t.getId(),
                t.getSettlementId(),
                t.getAmount(),
                t.getReceivedDate(),
                t.getReferenceNumber(),
                t.getNotes(),
                t.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()
            ))
            .toList();
        
        return new SettlementResponse(
            settlement.getId(),
            settlement.getClinicId(),
            settlement.getInsuranceClaimId(),
            settlement.getExpectedAmount(),
            settlement.getReceivedAmount(),
            settlement.getDifferenceAmount(),
            settlement.getStatus(),
            settlement.getReconciledAt(),
            settlement.getReconciledBy(),
            transactionResponses,
            settlement.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
            settlement.getUpdatedAt() != null ? settlement.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant() : null
        );
    }
}
