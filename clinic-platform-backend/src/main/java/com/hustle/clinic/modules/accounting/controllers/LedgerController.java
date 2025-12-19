package com.hustle.clinic.modules.accounting.controllers;

import com.hustle.clinic.modules.accounting.dto.response.LedgerTransactionResponse;
import com.hustle.clinic.modules.accounting.enums.LedgerEntrySourceType;
import com.hustle.clinic.modules.accounting.services.LedgerTransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Ledger Controller - Phase 6.1 General Ledger
 * 
 * READ-ONLY endpoints for querying ledger data
 * 
 * CRITICAL: NO POST/PUT/DELETE endpoints
 * - Ledger writes ONLY via internal service calls
 * - Ledger records facts from business events
 * - This API is for reporting/reconciliation only
 * 
 * Multi-tenant: Requires X-Clinic-Id header (but not used in Phase 6.1 queries)
 */
@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {
    
    private final LedgerTransactionService transactionService;
    
    public LedgerController(LedgerTransactionService transactionService) {
        this.transactionService = transactionService;
    }
    
    /**
     * GET /api/v1/ledger/transactions/{id}
     * 
     * Get transaction by ID
     * 
     * @param id Transaction ID
     * @return Transaction with entries
     */
    @GetMapping("/transactions/{id}")
    public ResponseEntity<LedgerTransactionResponse> getTransaction(
        @PathVariable UUID id,
        @RequestHeader("X-Clinic-Id") UUID clinicId
    ) {
        LedgerTransactionResponse response = transactionService.getById(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /api/v1/ledger/transactions/source/{sourceType}/{sourceId}
     * 
     * Get transaction by source (UNIQUE)
     * 
     * Example:
     * - GET /ledger/transactions/source/INVOICE/{invoice_id}
     * - GET /ledger/transactions/source/PAYMENT/{payment_id}
     * - GET /ledger/transactions/source/INSURANCE_SETTLEMENT/{settlement_id}
     * 
     * @param sourceType Source type (INVOICE, PAYMENT, INSURANCE_SETTLEMENT)
     * @param sourceId Source entity ID
     * @return Transaction with entries, or 404 if not found
     */
    @GetMapping("/transactions/source/{sourceType}/{sourceId}")
    public ResponseEntity<LedgerTransactionResponse> getTransactionBySource(
        @PathVariable LedgerEntrySourceType sourceType,
        @PathVariable UUID sourceId,
        @RequestHeader("X-Clinic-Id") UUID clinicId
    ) {
        LedgerTransactionResponse response = transactionService.getBySource(sourceType, sourceId);
        
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /api/v1/ledger/transactions/source/{sourceType}/{sourceId}/exists
     * 
     * Check if transaction exists for source
     * 
     * Useful for:
     * - Preventing duplicate ledger entries
     * - Checking if business event has been recorded
     * 
     * @param sourceType Source type
     * @param sourceId Source entity ID
     * @return true if exists
     */
    @GetMapping("/transactions/source/{sourceType}/{sourceId}/exists")
    public ResponseEntity<Boolean> checkTransactionExists(
        @PathVariable LedgerEntrySourceType sourceType,
        @PathVariable UUID sourceId,
        @RequestHeader("X-Clinic-Id") UUID clinicId
    ) {
        boolean exists = transactionService.existsBySource(sourceType, sourceId);
        return ResponseEntity.ok(exists);
    }
}
