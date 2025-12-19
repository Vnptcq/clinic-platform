-- V5: Create clinics table
CREATE TABLE clinics (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    address VARCHAR(500),
    phone VARCHAR(20),
    email VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_clinic_code ON clinics(code);
CREATE INDEX idx_clinic_status ON clinics(status);

-- Add comments
COMMENT ON TABLE clinics IS 'Clinic entities (multi-tenant root)';
COMMENT ON COLUMN clinics.code IS 'Unique human-readable clinic code';
COMMENT ON COLUMN clinics.status IS 'Clinic operational status';
