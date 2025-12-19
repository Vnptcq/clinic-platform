package com.hustle.clinic.modules.accounting.entities;

import com.hustle.clinic.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Ledger Entry Entity - Phase 6.1 General Ledger
 * 
 * Individual debit or credit line in a double-entry transaction
 * 
 * CRITICAL XOR CONSTRAINT:
 * - EXACTLY ONE of debit_amount OR credit_amount must be non-null
 * - NEVER both, NEVER neither
 * - Enforced by database CHECK constraint
 * 
 * IMMUTABILITY:
 * - APPEND-ONLY: No updates/deletes after creation
 * - Once recorded, amounts cannot be changed
 * - Corrections must be done via reversing entries
 * 
 * Examples:
 * - Debit entry: account_id={AR}, debit_amount=1000000, credit_amount=NULL
 * - Credit entry: account_id={REVENUE}, debit_amount=NULL, credit_amount=1000000
 */
@Entity
@Table(
    name = "ledger_entries",
    indexes = {
        @Index(name = "idx_ledger_entries_transaction", columnList = "transaction_id"),
        @Index(name = "idx_ledger_entries_account", columnList = "account_id"),
        @Index(name = "idx_ledger_entries_created", columnList = "created_at")
    }
)
public class LedgerEntry extends BaseEntity {
    
    /**
     * Foreign key to ledger_transactions
     */
    @NotNull(message = "Transaction is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false, columnDefinition = "BINARY(16)")
    private LedgerTransaction transaction;
    
    /**
     * Foreign key to accounts
     */
    @NotNull(message = "Account is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, columnDefinition = "BINARY(16)")
    private Account account;
    
    /**
     * Debit amount (left side of T-account)
     * NULL if this is a credit entry
     * Precision: DECIMAL(18,2) - up to 999,999,999,999,999.99
     */
    @DecimalMin(value = "0.01", message = "Debit amount must be at least 0.01")
    @Column(name = "debit_amount", precision = 18, scale = 2)
    private BigDecimal debitAmount;
    
    /**
     * Credit amount (right side of T-account)
     * NULL if this is a debit entry
     * Precision: DECIMAL(18,2) - up to 999,999,999,999,999.99
     */
    @DecimalMin(value = "0.01", message = "Credit amount must be at least 0.01")
    @Column(name = "credit_amount", precision = 18, scale = 2)
    private BigDecimal creditAmount;
    
    /**
     * System creation timestamp
     * APPEND-ONLY: This is when the ledger entry was created
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    /**
     * JPA lifecycle callback to set creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
    
    // Getters and Setters
    
    public LedgerTransaction getTransaction() {
        return transaction;
    }
    
    public void setTransaction(LedgerTransaction transaction) {
        this.transaction = transaction;
    }
    
    public Account getAccount() {
        return account;
    }
    
    public void setAccount(Account account) {
        this.account = account;
    }
    
    public BigDecimal getDebitAmount() {
        return debitAmount;
    }
    
    public void setDebitAmount(BigDecimal debitAmount) {
        this.debitAmount = debitAmount;
    }
    
    public BigDecimal getCreditAmount() {
        return creditAmount;
    }
    
    public void setCreditAmount(BigDecimal creditAmount) {
        this.creditAmount = creditAmount;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Business logic: Check if this is a debit entry
     */
    public boolean isDebit() {
        return debitAmount != null && creditAmount == null;
    }
    
    /**
     * Business logic: Check if this is a credit entry
     */
    public boolean isCredit() {
        return creditAmount != null && debitAmount == null;
    }
    
    /**
     * Business logic: Get the amount (debit or credit)
     */
    public BigDecimal getAmount() {
        return isDebit() ? debitAmount : creditAmount;
    }
}
