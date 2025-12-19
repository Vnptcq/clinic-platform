-- V14: Create appointments table
-- This table stores scheduled patient appointments with time conflict validation

CREATE TABLE appointments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    patient_id UUID NOT NULL,
    doctor_id UUID NOT NULL,
    room_id UUID,
    appointment_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    reason TEXT,
    notes TEXT,
    checked_in_at TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    cancellation_reason TEXT,
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_appointments_time CHECK (start_time < end_time),
    CONSTRAINT chk_appointments_status CHECK (
        status IN ('BOOKED', 'CHECKED_IN', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')
    ),
    
    -- Foreign keys (referential integrity)
    CONSTRAINT fk_appointments_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES staff(id) ON DELETE RESTRICT,
    CONSTRAINT fk_appointments_room FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL
);

-- Indexes for performance
CREATE INDEX idx_appointments_clinic_id ON appointments(clinic_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_appointments_patient_id ON appointments(patient_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_appointments_doctor_id ON appointments(doctor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_appointments_room_id ON appointments(room_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_appointments_date ON appointments(appointment_date) WHERE deleted_at IS NULL;
CREATE INDEX idx_appointments_status ON appointments(status) WHERE deleted_at IS NULL;

-- Composite index for overlap detection (critical for performance)
CREATE INDEX idx_appointments_doctor_date_time ON appointments(
    doctor_id, 
    appointment_date, 
    start_time, 
    end_time
) WHERE deleted_at IS NULL AND status NOT IN ('CANCELLED', 'COMPLETED');

-- Composite index for room overlap detection
CREATE INDEX idx_appointments_room_date_time ON appointments(
    room_id, 
    appointment_date, 
    start_time, 
    end_time
) WHERE deleted_at IS NULL AND room_id IS NOT NULL AND status NOT IN ('CANCELLED', 'COMPLETED');

-- Comment on table
COMMENT ON TABLE appointments IS 'Stores scheduled patient appointments with doctor, room, and time information';
COMMENT ON COLUMN appointments.status IS 'Status values: BOOKED, CHECKED_IN, IN_PROGRESS, COMPLETED, CANCELLED';
COMMENT ON COLUMN appointments.clinic_id IS 'Multi-tenant scoping - all appointments belong to a clinic';
COMMENT ON COLUMN appointments.doctor_id IS 'References staff table - must be a Doctor specialization';
