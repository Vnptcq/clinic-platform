-- V39__create_accounts.sql
-- Phase 6.1 General Ledger: Chart of Accounts
--
-- Standard accounting account types:
-- - 1xxx: ASSET (Cash, AR, Equipment)
-- - 2xxx: LIABILITY (AP, Loans)
-- - 3xxx: EQUITY (Capital, Retained Earnings)
-- - 4xxx: REVENUE (Service Revenue)
-- - 5xxx: EXPENSE (Salaries, Supplies)

CREATE TABLE accounts (
    id BINARY(16) NOT NULL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT chk_accounts_type CHECK (type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Indexes
CREATE UNIQUE INDEX idx_accounts_code ON accounts(code);
CREATE INDEX idx_accounts_type ON accounts(type);
CREATE INDEX idx_accounts_active ON accounts(active);

-- Seed standard accounts for clinic operations
INSERT INTO accounts (id, code, name, type, active, created_at) VALUES
-- ASSETS
(UNHEX(REPLACE(UUID(), '-', '')), '1100', 'Cash', 'ASSET', TRUE, NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), '1200', 'Accounts Receivable', 'ASSET', TRUE, NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), '1210', 'Insurance Receivable', 'ASSET', TRUE, NOW()),

-- LIABILITIES
(UNHEX(REPLACE(UUID(), '-', '')), '2100', 'Accounts Payable', 'LIABILITY', TRUE, NOW()),

-- EQUITY
(UNHEX(REPLACE(UUID(), '-', '')), '3100', 'Retained Earnings', 'EQUITY', TRUE, NOW()),

-- REVENUE
(UNHEX(REPLACE(UUID(), '-', '')), '4100', 'Service Revenue', 'REVENUE', TRUE, NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), '4200', 'Insurance Revenue', 'REVENUE', TRUE, NOW()),

-- EXPENSES
(UNHEX(REPLACE(UUID(), '-', '')), '5100', 'Salaries Expense', 'EXPENSE', TRUE, NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), '5200', 'Medical Supplies Expense', 'EXPENSE', TRUE, NOW()),
(UNHEX(REPLACE(UUID(), '-', '')), '5300', 'Utilities Expense', 'EXPENSE', TRUE, NOW());
