-- V26: Create prescriptions table
-- Phase 4.4: Prescription & Medication

CREATE TABLE prescriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    medical_record_id UUID NOT NULL,
    prescribed_by UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    issued_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    cancelled_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,

    -- Foreign key to medical records
    CONSTRAINT fk_prescription_medical_record
        FOREIGN KEY (medical_record_id)
        REFERENCES medical_records(id),

    -- CRITICAL: ONE prescription per medical record
    CONSTRAINT uq_prescription_medical_record
        UNIQUE (medical_record_id, clinic_id),

    -- Check constraints for workflow states
    CONSTRAINT chk_prescription_status
        CHECK (status IN ('DRAFT', 'ISSUED', 'DISPENSED', 'CANCELLED')),

    -- ISSUED prescriptions must have issued_at
    CONSTRAINT chk_prescription_issued_at
        CHECK (
            (status = 'ISSUED' AND issued_at IS NOT NULL) OR
            (status != 'ISSUED')
        ),

    -- CANCELLED prescriptions must have cancelled_at and cancelled_reason
    CONSTRAINT chk_prescription_cancelled
        CHECK (
            (status = 'CANCELLED' AND cancelled_at IS NOT NULL AND cancelled_reason IS NOT NULL) OR
            (status != 'CANCELLED')
        )
);

-- Indexes for prescriptions
CREATE INDEX idx_prescriptions_clinic_id ON prescriptions(clinic_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescriptions_medical_record_id ON prescriptions(medical_record_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescriptions_prescribed_by ON prescriptions(prescribed_by) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescriptions_status ON prescriptions(status) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescriptions_clinic_status ON prescriptions(clinic_id, status) WHERE deleted_at IS NULL;

-- Comments
COMMENT ON TABLE prescriptions IS 'Prescription orders for medications';
COMMENT ON COLUMN prescriptions.status IS 'Workflow: DRAFT → ISSUED (immutable) → DISPENSED (final) | CANCELLED';
COMMENT ON COLUMN prescriptions.prescribed_by IS 'UUID of Doctor who prescribed';
COMMENT ON COLUMN prescriptions.issued_at IS 'When prescription was issued (becomes immutable)';
COMMENT ON COLUMN prescriptions.cancelled_at IS 'When prescription was cancelled';
COMMENT ON COLUMN prescriptions.cancelled_reason IS 'Reason for cancellation (REQUIRED when cancelled)';
COMMENT ON CONSTRAINT uq_prescription_medical_record ON prescriptions IS 'ONE prescription per medical record';
