-- V6: Create departments table
CREATE TABLE departments (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50) NOT NULL,
    clinic_id UUID NOT NULL,
    description VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    CONSTRAINT fk_dept_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id),
    CONSTRAINT uk_dept_code_clinic UNIQUE (code, clinic_id)
);

-- Create indexes
CREATE INDEX idx_dept_clinic ON departments(clinic_id);
CREATE INDEX idx_dept_code ON departments(code);

-- Add comments
COMMENT ON TABLE departments IS 'Departments within clinics';
COMMENT ON COLUMN departments.code IS 'Department code (unique per clinic)';
