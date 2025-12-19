package com.hustle.clinic.modules.insurance.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Insurance Settlement Transaction Entity - Phase 5.4 Insurance Reconciliation
 * 
 * CRITICAL PURPOSE:
 * - Record each actual money receipt from insurance
 * - Support multi-payment reconciliation (BHYT may pay in installments)
 * - Provide audit trail for each payment
 * 
 * BUSINESS RULES:
 * - N transactions can belong to 1 settlement
 * - Each transaction is IMMUTABLE once created
 * - Transactions are appended, never modified
 * - referenceNumber links to bank statement or insurance payment notice
 * 
 * Relationships:
 * - N InsuranceSettlementTransaction → 1 InsuranceSettlement
 */
@Entity
@Table(name = "insurance_settlement_transactions")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceSettlementTransaction extends BaseEntity {
    
    /**
     * Settlement ID - Link to parent settlement
     */
    @Column(name = "settlement_id", nullable = false)
    private UUID settlementId;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;
    
    /**
     * Amount - Money received in this transaction
     * Must be positive
     */
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;
    
    /**
     * Received Date - When money was received (date only, no time)
     * This is the ACCOUNTING date (not system timestamp)
     */
    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate;
    
    /**
     * Reference Number - Bank statement or insurance payment reference
     * e.g., "BHYT-2025-001234" or bank transfer ID
     */
    @Column(name = "reference_number", nullable = false, length = 100)
    private String referenceNumber;
    
    /**
     * Notes - Optional additional information
     * e.g., "First installment 50%" or "Final payment"
     */
    @Column(name = "notes", length = 500)
    private String notes;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = java.time.LocalDateTime.now();
        }
    }
}
