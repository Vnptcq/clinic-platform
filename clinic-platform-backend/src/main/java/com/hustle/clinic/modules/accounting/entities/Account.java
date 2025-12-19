package com.hustle.clinic.modules.accounting.entities;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.accounting.enums.AccountType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Account Entity - Phase 6.1 General Ledger
 * 
 * Chart of Accounts: Defines all accounts used in double-entry accounting
 * 
 * IMMUTABILITY RULES:
 * - Code CANNOT be changed after creation
 * - Name CAN be updated (if needed for corrections)
 * - Type CANNOT be changed (affects balance calculation)
 * - Account CANNOT be deleted if referenced in ledger_entries
 * - Active flag can be toggled to prevent new transactions
 * 
 * Standard Account Codes:
 * - 1xxx: ASSET (e.g., 1100 = Cash, 1200 = Accounts Receivable)
 * - 2xxx: LIABILITY (e.g., 2100 = Accounts Payable)
 * - 3xxx: EQUITY (e.g., 3100 = Retained Earnings)
 * - 4xxx: REVENUE (e.g., 4100 = Service Revenue)
 * - 5xxx: EXPENSE (e.g., 5100 = Salaries Expense)
 */
@Entity
@Table(
    name = "accounts",
    indexes = {
        @Index(name = "idx_accounts_code", columnList = "code", unique = true),
        @Index(name = "idx_accounts_type", columnList = "type"),
        @Index(name = "idx_accounts_active", columnList = "active")
    }
)
public class Account extends BaseEntity {
    
    /**
     * Unique account code (e.g., "1100", "4100")
     * IMMUTABLE after creation
     */
    @NotBlank(message = "Account code is required")
    @Size(max = 20, message = "Account code must be at most 20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String code;
    
    /**
     * Account name (e.g., "Cash", "Service Revenue")
     */
    @NotBlank(message = "Account name is required")
    @Size(max = 100, message = "Account name must be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String name;
    
    /**
     * Account type (ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE)
     * IMMUTABLE after creation
     */
    @NotNull(message = "Account type is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountType type;
    
    /**
     * Active flag
     * Inactive accounts cannot be used in new transactions
     */
    @Column(nullable = false)
    private boolean active = true;
    
    /**
     * Creation timestamp
     */
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    /**
     * JPA lifecycle callback to set creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
    
    // Getters and Setters
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public AccountType getType() {
        return type;
    }
    
    public void setType(AccountType type) {
        this.type = type;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Business logic: Check if account can be used in new transactions
     */
    public boolean canBeUsed() {
        return active;
    }
}
