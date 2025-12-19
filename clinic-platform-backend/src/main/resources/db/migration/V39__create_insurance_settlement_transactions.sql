-- Phase 5.4: Insurance Reconciliation - Settlement Transaction Table
-- Purpose: Record each payment received from BHYT (supports installments)

CREATE TABLE insurance_settlement_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    settlement_id UUID NOT NULL,
    amount NUMERIC(18, 2) NOT NULL,
    received_date DATE NOT NULL,
    reference_number VARCHAR(100) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    
    -- Amount must be positive
    CONSTRAINT ck_transaction_amount CHECK (amount > 0),
    
    -- Foreign key to settlement
    CONSTRAINT fk_settlement FOREIGN KEY (settlement_id) REFERENCES insurance_settlements(id)
);

-- Index for settlement queries
CREATE INDEX idx_settlement_transactions_settlement ON insurance_settlement_transactions(settlement_id, received_date) WHERE deleted_at IS NULL;

COMMENT ON TABLE insurance_settlement_transactions IS 'Phase 5.4: Each payment received from BHYT (supports multi-payment installments)';
COMMENT ON COLUMN insurance_settlement_transactions.reference_number IS 'BHYT payment reference (e.g., bank transaction ID)';
COMMENT ON COLUMN insurance_settlement_transactions.received_date IS 'Date money was actually received';
COMMENT ON COLUMN insurance_settlement_transactions.amount IS 'Amount received in this transaction';
