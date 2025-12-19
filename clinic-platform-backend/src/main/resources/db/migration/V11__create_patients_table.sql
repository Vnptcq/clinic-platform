-- V11: Create patients table
CREATE TABLE patients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    medical_record_number VARCHAR(50) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    dob DATE,
    gender VARCHAR(10),
    blood_type VARCHAR(10),
    height DECIMAL(5,2),
    weight DECIMAL(5,2),
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(500),
    chronic_diseases TEXT,
    allergies_text TEXT,
    emergency_contact_name VARCHAR(200),
    emergency_contact_phone VARCHAR(20),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_at TIMESTAMP,
    updated_by UUID,
    deleted_at TIMESTAMP,
    CONSTRAINT fk_patient_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id),
    CONSTRAINT uk_patient_mrn_clinic UNIQUE (medical_record_number, clinic_id)
);

-- Indexes for patients table
CREATE INDEX idx_patient_clinic ON patients(clinic_id);
CREATE INDEX idx_patient_mrn ON patients(medical_record_number);
CREATE INDEX idx_patient_name ON patients(full_name);
CREATE INDEX idx_patient_phone ON patients(phone);
CREATE INDEX idx_patient_deleted ON patients(deleted_at);

-- Comments
COMMENT ON TABLE patients IS 'Patient medical records - scoped by clinic for multi-tenancy';
COMMENT ON COLUMN patients.medical_record_number IS 'Unique per clinic, format: BN-<CLINIC_CODE>-000001';
COMMENT ON COLUMN patients.deleted_at IS 'Soft delete timestamp';
