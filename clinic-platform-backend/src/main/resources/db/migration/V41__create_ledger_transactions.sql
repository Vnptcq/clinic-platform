-- V40__create_ledger_transactions.sql
-- Phase 6.1 General Ledger: Transaction header
--
-- CRITICAL: UNIQUE(source_type, source_id)
-- One transaction per business event (Invoice, Payment, Settlement)

CREATE TABLE ledger_transactions (
    id BINARY(16) NOT NULL PRIMARY KEY,
    source_type VARCHAR(30) NOT NULL,
    source_id BINARY(16) NOT NULL,
    description VARCHAR(500) NOT NULL,
    transaction_date TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT chk_ledger_transactions_source_type 
        CHECK (source_type IN ('INVOICE', 'PAYMENT', 'INSURANCE_SETTLEMENT', 'WRITE_OFF')),
    CONSTRAINT uq_ledger_transactions_source UNIQUE (source_type, source_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Indexes
CREATE UNIQUE INDEX idx_ledger_transactions_source ON ledger_transactions(source_type, source_id);
CREATE INDEX idx_ledger_transactions_date ON ledger_transactions(transaction_date);
CREATE INDEX idx_ledger_transactions_created ON ledger_transactions(created_at);
