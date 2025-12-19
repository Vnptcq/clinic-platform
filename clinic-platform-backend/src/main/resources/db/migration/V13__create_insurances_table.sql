-- V13: Create insurances table
CREATE TABLE insurances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    provider VARCHAR(200) NOT NULL,
    policy_number VARCHAR(100) NOT NULL,
    expiry_date DATE,
    coverage_percentage INTEGER,
    max_coverage_amount DECIMAL(15,2),
    is_primary BOOLEAN DEFAULT false,
    notes TEXT,
    deleted_at TIMESTAMP,
    CONSTRAINT fk_insurance_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT chk_coverage_percentage CHECK (coverage_percentage >= 0 AND coverage_percentage <= 100)
);

-- Indexes for insurances table
CREATE INDEX idx_insurance_patient ON insurances(patient_id);
CREATE INDEX idx_insurance_policy ON insurances(policy_number);
CREATE INDEX idx_insurance_deleted ON insurances(deleted_at);

-- Comments
COMMENT ON TABLE insurances IS 'Patient insurance policies';
COMMENT ON COLUMN insurances.is_primary IS 'Whether this is the primary insurance for the patient';
COMMENT ON COLUMN insurances.coverage_percentage IS 'Coverage percentage (0-100)';
COMMENT ON COLUMN insurances.deleted_at IS 'Soft delete timestamp';
