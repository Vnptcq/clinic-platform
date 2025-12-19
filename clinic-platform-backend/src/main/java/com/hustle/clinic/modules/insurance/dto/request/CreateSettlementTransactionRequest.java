package com.hustle.clinic.modules.insurance.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Create Settlement Transaction Request DTO - Phase 5.4 Insurance Reconciliation
 * 
 * Records a new payment received from insurance
 * 
 * VALIDATION RULES:
 * - amount must be positive
 * - receivedDate required (accounting date)
 * - referenceNumber required (bank/insurance ref)
 * - notes optional
 * 
 * @param amount - Money received (must be > 0)
 * @param receivedDate - Date money was received
 * @param referenceNumber - Bank statement or insurance payment reference
 * @param notes - Optional additional information
 */
public record CreateSettlementTransactionRequest(
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    BigDecimal amount,
    
    @NotNull(message = "Received date is required")
    LocalDate receivedDate,
    
    @NotBlank(message = "Reference number is required")
    @Size(max = 100, message = "Reference number cannot exceed 100 characters")
    String referenceNumber,
    
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    String notes
) {}
