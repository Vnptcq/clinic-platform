-- V31: Create insurance_policies table
CREATE TABLE insurance_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id BIGINT NOT NULL,
    provider_name VARCHAR(255) NOT NULL,
    policy_number VARCHAR(100) NOT NULL,
    patient_id BIGINT NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uk_policy_number UNIQUE (clinic_id, policy_number),
    CONSTRAINT fk_policy_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT chk_policy_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'EXPIRED')),
    CONSTRAINT chk_policy_dates CHECK (valid_to > valid_from)
);

-- Indexes
CREATE INDEX idx_insurance_policies_clinic ON insurance_policies(clinic_id);
CREATE INDEX idx_insurance_policies_patient ON insurance_policies(patient_id);
CREATE INDEX idx_insurance_policies_status ON insurance_policies(status);
CREATE INDEX idx_insurance_policies_validity ON insurance_policies(valid_from, valid_to);

-- Comments
COMMENT ON TABLE insurance_policies IS 'Insurance policies for patients (Vietnamese BHYT/Health Insurance)';
COMMENT ON COLUMN insurance_policies.provider_name IS 'Insurance provider name (e.g., Vietnam Social Security, private insurers)';
COMMENT ON COLUMN insurance_policies.policy_number IS 'Unique policy number (e.g., BHYT card number)';
COMMENT ON COLUMN insurance_policies.status IS 'Policy status: ACTIVE (can be used), SUSPENDED (temporarily disabled), EXPIRED (past validity)';
