-- V41__create_ledger_entries.sql
-- Phase 6.1 General Ledger: Transaction lines (debits and credits)
--
-- CRITICAL XOR CONSTRAINT:
-- EXACTLY ONE of debit_amount OR credit_amount must be non-null
-- Enforced by CHECK constraint

CREATE TABLE ledger_entries (
    id BINARY(16) NOT NULL PRIMARY KEY,
    transaction_id BINARY(16) NOT NULL,
    account_id BINARY(16) NOT NULL,
    debit_amount DECIMAL(18,2) NULL,
    credit_amount DECIMAL(18,2) NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_ledger_entries_transaction 
        FOREIGN KEY (transaction_id) REFERENCES ledger_transactions(id),
    CONSTRAINT fk_ledger_entries_account 
        FOREIGN KEY (account_id) REFERENCES accounts(id),
    CONSTRAINT chk_ledger_entries_xor 
        CHECK (
            (debit_amount IS NOT NULL AND credit_amount IS NULL) OR
            (debit_amount IS NULL AND credit_amount IS NOT NULL)
        ),
    CONSTRAINT chk_ledger_entries_debit_positive 
        CHECK (debit_amount IS NULL OR debit_amount >= 0.01),
    CONSTRAINT chk_ledger_entries_credit_positive 
        CHECK (credit_amount IS NULL OR credit_amount >= 0.01)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Indexes
CREATE INDEX idx_ledger_entries_transaction ON ledger_entries(transaction_id);
CREATE INDEX idx_ledger_entries_account ON ledger_entries(account_id);
CREATE INDEX idx_ledger_entries_created ON ledger_entries(created_at);
