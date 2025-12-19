-- Add patient status field
-- Phase 7.2: Patient-Centric API Layer

ALTER TABLE patients
ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
CONSTRAINT chk_patient_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DECEASED'));

-- Add index for filtering by status
CREATE INDEX idx_patient_status ON patients(status);

-- Comments
COMMENT ON COLUMN patients.status IS 'Patient status: ACTIVE (can receive care), INACTIVE (read-only), DECEASED (read-only, no new appointments)';
