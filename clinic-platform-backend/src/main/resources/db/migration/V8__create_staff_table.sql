-- V8: Create staff table with Single Table Inheritance
CREATE TABLE staff (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    clinic_id UUID NOT NULL,
    department_id UUID,
    staff_type VARCHAR(20) NOT NULL,
    employment_status VARCHAR(20) NOT NULL,
    employee_id VARCHAR(50),
    job_title VARCHAR(200),
    hire_date DATE,
    termination_date DATE,
    -- Doctor-specific fields
    license_number VARCHAR(100),
    years_of_experience INTEGER,
    education VARCHAR(500),
    -- Nurse-specific fields
    certification VARCHAR(100),
    nurse_level VARCHAR(50),
    -- Shared field for both Doctor and Nurse
    specialization VARCHAR(200),
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    CONSTRAINT fk_staff_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_staff_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id),
    CONSTRAINT fk_staff_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT uk_staff_user_clinic UNIQUE (user_id, clinic_id)
);

-- Create indexes
CREATE INDEX idx_staff_user ON staff(user_id);
CREATE INDEX idx_staff_clinic ON staff(clinic_id);
CREATE INDEX idx_staff_dept ON staff(department_id);
CREATE INDEX idx_staff_type ON staff(staff_type);
CREATE INDEX idx_staff_status ON staff(employment_status);

-- Add comments
COMMENT ON TABLE staff IS 'Staff assignments (clinic employees) using Single Table Inheritance';
COMMENT ON COLUMN staff.staff_type IS 'Discriminator column: DOCTOR, NURSE, RECEPTIONIST, CASHIER, etc.';
COMMENT ON COLUMN staff.user_id IS 'Reference to system user (one user can have multiple staff assignments)';
COMMENT ON COLUMN staff.clinic_id IS 'Clinic where this staff assignment exists';
COMMENT ON COLUMN staff.license_number IS 'Doctor only: Medical license number';
COMMENT ON COLUMN staff.specialization IS 'Doctor/Nurse: Medical/nursing specialization';
COMMENT ON COLUMN staff.certification IS 'Nurse only: Nursing certification (e.g., RN, LPN)';
COMMENT ON COLUMN staff.nurse_level IS 'Nurse only: Nursing level or grade';
