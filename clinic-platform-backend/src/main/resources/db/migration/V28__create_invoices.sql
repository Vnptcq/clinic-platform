-- V28: Create invoices table
-- Phase 5.1: Billing Core

CREATE TABLE invoices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    patient_id UUID NOT NULL,
    appointment_id UUID NOT NULL,
    invoice_number VARCHAR(50) UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    subtotal_amount DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    insurance_covered_amount DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(18, 2) NOT NULL DEFAULT 0.00,
    issued_at TIMESTAMP,
    issued_by UUID,
    cancelled_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,

    -- Foreign key to appointments
    CONSTRAINT fk_invoice_appointment
        FOREIGN KEY (appointment_id)
        REFERENCES appointments(id),

    -- CRITICAL: ONE invoice per appointment
    CONSTRAINT uq_invoice_appointment
        UNIQUE (appointment_id),

    -- Check constraints for workflow states
    CONSTRAINT chk_invoice_status
        CHECK (status IN ('DRAFT', 'ISSUED', 'PAID', 'CANCELLED')),

    -- ISSUED invoices must have invoice_number and issued_at
    CONSTRAINT chk_invoice_issued
        CHECK (
            (status = 'ISSUED' AND invoice_number IS NOT NULL AND issued_at IS NOT NULL) OR
            (status != 'ISSUED')
        ),

    -- CANCELLED invoices must have cancelled_reason
    CONSTRAINT chk_invoice_cancelled_reason
        CHECK (
            (status = 'CANCELLED' AND cancelled_reason IS NOT NULL) OR
            (status != 'CANCELLED')
        ),

    -- Amounts must be non-negative
    CONSTRAINT chk_invoice_subtotal_positive
        CHECK (subtotal_amount >= 0),
    
    CONSTRAINT chk_invoice_tax_positive
        CHECK (tax_amount >= 0),
    
    CONSTRAINT chk_invoice_discount_positive
        CHECK (discount_amount >= 0),
    
    CONSTRAINT chk_invoice_insurance_positive
        CHECK (insurance_covered_amount >= 0),
    
    CONSTRAINT chk_invoice_total_positive
        CHECK (total_amount >= 0)
);

-- Indexes for invoices
CREATE INDEX idx_invoices_clinic_id ON invoices(clinic_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoices_patient_id ON invoices(patient_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoices_appointment_id ON invoices(appointment_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoices_status ON invoices(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoices_clinic_status ON invoices(clinic_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoices_invoice_number ON invoices(invoice_number) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoices_issued_at ON invoices(issued_at) WHERE deleted_at IS NULL AND issued_at IS NOT NULL;

-- Comments
COMMENT ON TABLE invoices IS 'Invoices for medical services and prescriptions';
COMMENT ON COLUMN invoices.status IS 'Workflow: DRAFT → ISSUED (immutable) → PAID (final) | CANCELLED';
COMMENT ON COLUMN invoices.invoice_number IS 'Human-readable unique identifier (format: INV-YYYYMM-NNNNN)';
COMMENT ON COLUMN invoices.subtotal_amount IS 'Sum of all invoice items (SNAPSHOT)';
COMMENT ON COLUMN invoices.tax_amount IS 'Tax amount (SNAPSHOT, configurable rate)';
COMMENT ON COLUMN invoices.discount_amount IS 'Discount amount (manual, future enhancement)';
COMMENT ON COLUMN invoices.insurance_covered_amount IS 'Insurance covered amount (Phase 5.2)';
COMMENT ON COLUMN invoices.total_amount IS 'Total = subtotal + tax - discount - insurance';
COMMENT ON COLUMN invoices.issued_at IS 'When invoice was issued (becomes immutable)';
COMMENT ON COLUMN invoices.issued_by IS 'UUID of user who issued the invoice';
COMMENT ON COLUMN invoices.cancelled_reason IS 'Reason for cancellation (REQUIRED when cancelled)';
COMMENT ON CONSTRAINT uq_invoice_appointment ON invoices IS 'ONE invoice per appointment';
