-- V33: Create insurance_claims table
CREATE TABLE insurance_claims (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id BIGINT NOT NULL,
    invoice_id UUID NOT NULL,
    policy_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    total_invoice_amount DECIMAL(18, 2) NOT NULL,
    insurance_amount DECIMAL(18, 2) NOT NULL,
    patient_pay_amount DECIMAL(18, 2) NOT NULL,
    submitted_at TIMESTAMP,
    approved_at TIMESTAMP,
    approved_by VARCHAR(255),
    rejected_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uk_claim_invoice UNIQUE (invoice_id),
    CONSTRAINT fk_claim_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE RESTRICT,
    CONSTRAINT fk_claim_policy FOREIGN KEY (policy_id) REFERENCES insurance_policies(id),
    CONSTRAINT chk_claim_status CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED', 'PAID')),
    CONSTRAINT chk_claim_amounts CHECK (
        total_invoice_amount >= 0 AND 
        insurance_amount >= 0 AND 
        patient_pay_amount >= 0
    ),
    CONSTRAINT chk_claim_balance CHECK (total_invoice_amount = insurance_amount + patient_pay_amount),
    CONSTRAINT chk_claim_rejected CHECK (status != 'REJECTED' OR rejected_reason IS NOT NULL)
);

-- Indexes
CREATE UNIQUE INDEX idx_insurance_claims_invoice ON insurance_claims(invoice_id);
CREATE INDEX idx_insurance_claims_policy ON insurance_claims(policy_id);
CREATE INDEX idx_insurance_claims_clinic ON insurance_claims(clinic_id);
CREATE INDEX idx_insurance_claims_status ON insurance_claims(status);

-- Comments
COMMENT ON TABLE insurance_claims IS 'Insurance claims for invoices (ONE per invoice)';
COMMENT ON COLUMN insurance_claims.status IS 'DRAFT → SUBMITTED → APPROVED|REJECTED → PAID (IMMUTABLE after APPROVED/REJECTED)';
COMMENT ON COLUMN insurance_claims.total_invoice_amount IS 'Snapshot of invoice.total_amount (immutable)';
COMMENT ON COLUMN insurance_claims.insurance_amount IS 'Amount covered by insurance (sum of claim items)';
COMMENT ON COLUMN insurance_claims.patient_pay_amount IS 'Amount patient must pay (total - insurance)';
COMMENT ON CONSTRAINT uk_claim_invoice ON insurance_claims IS 'ONE claim per invoice';
COMMENT ON CONSTRAINT chk_claim_balance ON insurance_claims IS 'Formula: total = insurance + patient_pay';
