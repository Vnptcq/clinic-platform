-- Phase 5.4: Insurance Reconciliation - Settlement Table
-- Purpose: Track actual money received from BHYT vs approved claim amounts

CREATE TABLE insurance_settlements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    insurance_claim_id UUID NOT NULL,
    expected_amount NUMERIC(18, 2) NOT NULL,
    received_amount NUMERIC(18, 2) NOT NULL DEFAULT 0,
    difference_amount NUMERIC(18, 2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reconciled_at TIMESTAMP,
    reconciled_by UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_at TIMESTAMP,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- ONE settlement per claim
    CONSTRAINT uk_insurance_claim UNIQUE (insurance_claim_id),
    
    -- Status constraint
    CONSTRAINT ck_settlement_status CHECK (status IN ('PENDING', 'MATCHED', 'SHORT_PAID', 'OVER_PAID')),
    
    -- Foreign key to insurance claim
    CONSTRAINT fk_insurance_claim FOREIGN KEY (insurance_claim_id) REFERENCES insurance_claims(id)
);

-- Index for multi-tenant queries
CREATE INDEX idx_insurance_settlements_clinic ON insurance_settlements(clinic_id) WHERE deleted_at IS NULL;

-- Index for status queries
CREATE INDEX idx_insurance_settlements_status ON insurance_settlements(clinic_id, status) WHERE deleted_at IS NULL;

-- Index for aging analysis (PENDING settlements)
CREATE INDEX idx_insurance_settlements_pending ON insurance_settlements(clinic_id, created_at) WHERE status = 'PENDING' AND deleted_at IS NULL;

COMMENT ON TABLE insurance_settlements IS 'Phase 5.4: Tracks actual insurance money received vs approved claim amounts';
COMMENT ON COLUMN insurance_settlements.expected_amount IS 'From InsuranceClaim.insuranceAmount (approved amount)';
COMMENT ON COLUMN insurance_settlements.received_amount IS 'Sum of all transaction amounts';
COMMENT ON COLUMN insurance_settlements.difference_amount IS 'expectedAmount - receivedAmount (negative = overpaid)';
COMMENT ON COLUMN insurance_settlements.status IS 'PENDING (waiting), MATCHED (exact), SHORT_PAID (partial), OVER_PAID (excess)';
COMMENT ON COLUMN insurance_settlements.reconciled_at IS 'When settlement became MATCHED/SHORT_PAID/OVER_PAID (immutable after)';
