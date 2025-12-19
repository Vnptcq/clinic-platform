-- V35: Create insurance_payments table
CREATE TABLE insurance_payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL,
    invoice_id UUID NOT NULL,
    payment_id UUID,
    amount DECIMAL(18, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uk_insurance_payment_claim UNIQUE (claim_id),
    CONSTRAINT fk_insurance_payment_claim FOREIGN KEY (claim_id) REFERENCES insurance_claims(id),
    CONSTRAINT fk_insurance_payment_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    CONSTRAINT fk_insurance_payment_payment FOREIGN KEY (payment_id) REFERENCES payments(id),
    CONSTRAINT chk_insurance_payment_status CHECK (status IN ('PENDING', 'PAID', 'REJECTED')),
    CONSTRAINT chk_insurance_payment_amount CHECK (amount > 0)
);

-- Indexes
CREATE UNIQUE INDEX idx_insurance_payments_claim ON insurance_payments(claim_id);
CREATE INDEX idx_insurance_payments_invoice ON insurance_payments(invoice_id);
CREATE INDEX idx_insurance_payments_payment ON insurance_payments(payment_id);

-- Comments
COMMENT ON TABLE insurance_payments IS 'Insurance payment records (ONE per claim, links to Payment entity)';
COMMENT ON COLUMN insurance_payments.payment_id IS 'FK to payments table (Payment.method = INSURANCE)';
COMMENT ON COLUMN insurance_payments.amount IS 'Snapshot of claim.insurance_amount';
COMMENT ON COLUMN insurance_payments.status IS 'PENDING → PAID | REJECTED';
COMMENT ON CONSTRAINT uk_insurance_payment_claim ON insurance_payments IS 'ONE payment per claim';
