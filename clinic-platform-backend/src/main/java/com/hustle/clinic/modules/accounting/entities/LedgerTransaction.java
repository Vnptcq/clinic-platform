package com.hustle.clinic.modules.accounting.entities;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.accounting.enums.LedgerEntrySourceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Ledger Transaction Entity - Phase 6.1 General Ledger
 * 
 * Represents ONE business event in double-entry accounting
 * Contains N ledger entries (minimum 2: one debit, one credit)
 * 
 * CRITICAL RULES:
 * 1. UNIQUE(source_type, source_id) - One transaction per business event
 * 2. APPEND-ONLY - No updates/deletes after creation
 * 3. Balance validation: SUM(debit) MUST equal SUM(credit) in entries
 * 
 * Examples:
 * - Invoice issued: source_type=INVOICE, source_id={invoice_id}
 * - Payment completed: source_type=PAYMENT, source_id={payment_id}
 * - Settlement reconciled: source_type=INSURANCE_SETTLEMENT, source_id={settlement_id}
 */
@Entity
@Table(
    name = "ledger_transactions",
    indexes = {
        @Index(name = "idx_ledger_transactions_source", columnList = "source_type,source_id", unique = true),
        @Index(name = "idx_ledger_transactions_date", columnList = "transaction_date"),
        @Index(name = "idx_ledger_transactions_created", columnList = "created_at")
    }
)
public class LedgerTransaction extends BaseEntity {
    
    /**
     * Source type: INVOICE, PAYMENT, INSURANCE_SETTLEMENT, WRITE_OFF
     */
    @NotNull(message = "Source type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 30)
    private LedgerEntrySourceType sourceType;
    
    /**
     * Source entity ID (UUID of Invoice/Payment/InsuranceSettlement)
     * Combined with source_type forms UNIQUE constraint
     */
    @NotNull(message = "Source ID is required")
    @Column(name = "source_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID sourceId;
    
    /**
     * Human-readable description of the transaction
     * Examples:
     * - "Invoice #INV-2024-001 issued"
     * - "Payment #PAY-2024-001 received"
     * - "Insurance settlement for claim #BHYT-2024-001"
     */
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must be at most 500 characters")
    @Column(nullable = false, length = 500)
    private String description;
    
    /**
     * Business date of the transaction
     * NOT the same as created_at (which is system timestamp)
     * For invoices: issued_at
     * For payments: completed_at
     * For settlements: reconciled_at
     */
    @NotNull(message = "Transaction date is required")
    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;
    
    /**
     * System creation timestamp
     * APPEND-ONLY: This is when the ledger entry was created
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    /**
     * Ledger entries (debits and credits)
     * Cascade: Entries are deleted if transaction is deleted (but deletion should never happen)
     */
    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<LedgerEntry> entries = new ArrayList<>();
    
    /**
     * JPA lifecycle callback to set creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
    
    // Getters and Setters
    
    public LedgerEntrySourceType getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(LedgerEntrySourceType sourceType) {
        this.sourceType = sourceType;
    }
    
    public UUID getSourceId() {
        return sourceId;
    }
    
    public void setSourceId(UUID sourceId) {
        this.sourceId = sourceId;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Instant getTransactionDate() {
        return transactionDate;
    }
    
    public void setTransactionDate(Instant transactionDate) {
        this.transactionDate = transactionDate;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public List<LedgerEntry> getEntries() {
        return entries;
    }
    
    public void setEntries(List<LedgerEntry> entries) {
        this.entries = entries;
    }
    
    /**
     * Business logic: Add entry to transaction
     */
    public void addEntry(LedgerEntry entry) {
        entries.add(entry);
        entry.setTransaction(this);
    }
}
