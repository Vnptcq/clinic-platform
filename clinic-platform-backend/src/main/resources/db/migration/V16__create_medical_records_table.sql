-- Migration: Create medical_records table with immutability support
-- CRITICAL: record_hash ensures data integrity via SHA-256
-- RULE: Editable ONLY when is_finalized = false

CREATE TABLE medical_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    patient_id UUID NOT NULL,
    doctor_id UUID NOT NULL,
    appointment_id UUID NOT NULL,
    
    -- Medical data
    chief_complaint TEXT NOT NULL,
    icd10_main VARCHAR(10),
    icd10_sub VARCHAR(10),
    diagnosis TEXT,
    treatment_plan TEXT,
    vital_signs_json JSONB,
    follow_up_date DATE,
    
    -- Immutability controls
    is_finalized BOOLEAN NOT NULL DEFAULT FALSE,
    record_hash VARCHAR(64),
    finalized_at TIMESTAMP,
    finalized_by UUID,
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by UUID,
    deleted_at TIMESTAMP,
    deleted_by UUID,
    
    CONSTRAINT fk_medical_records_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id),
    CONSTRAINT fk_medical_records_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_medical_records_doctor FOREIGN KEY (doctor_id) REFERENCES staff(id),
    CONSTRAINT fk_medical_records_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id),
    CONSTRAINT fk_medical_records_finalized_by FOREIGN KEY (finalized_by) REFERENCES users(id),
    CONSTRAINT uk_medical_records_appointment UNIQUE (appointment_id)
);

-- Indexes for performance
CREATE INDEX idx_medical_records_clinic_id ON medical_records(clinic_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_records_patient_id ON medical_records(patient_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_records_doctor_id ON medical_records(doctor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_records_appointment_id ON medical_records(appointment_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_records_finalized ON medical_records(is_finalized, finalized_at) WHERE deleted_at IS NULL;

-- GIN index for JSONB vital signs search
CREATE INDEX idx_medical_records_vital_signs ON medical_records USING GIN (vital_signs_json);

-- Comments
COMMENT ON TABLE medical_records IS 'Electronic Medical Records (EMR) with immutability enforcement';
COMMENT ON COLUMN medical_records.is_finalized IS 'Once TRUE, record becomes immutable (no update/delete allowed)';
COMMENT ON COLUMN medical_records.record_hash IS 'SHA-256 hash of all critical fields for tamper detection';
COMMENT ON COLUMN medical_records.vital_signs_json IS 'Vital signs stored as JSONB for flexible structure';
