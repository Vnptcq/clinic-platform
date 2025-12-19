-- V9: Create work_shifts table
CREATE TABLE work_shifts (
    id UUID PRIMARY KEY,
    staff_id UUID NOT NULL,
    clinic_id UUID NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    CONSTRAINT fk_shift_staff FOREIGN KEY (staff_id) REFERENCES staff(id),
    CONSTRAINT fk_shift_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id),
    CONSTRAINT uk_shift_staff_day_time UNIQUE (staff_id, day_of_week, start_time)
);

-- Create indexes
CREATE INDEX idx_shift_staff ON work_shifts(staff_id);
CREATE INDEX idx_shift_clinic ON work_shifts(clinic_id);
CREATE INDEX idx_shift_day ON work_shifts(day_of_week);

-- Add comments
COMMENT ON TABLE work_shifts IS 'Recurring work shifts for staff availability planning';
COMMENT ON COLUMN work_shifts.day_of_week IS 'Day of week: MONDAY, TUESDAY, etc.';
COMMENT ON COLUMN work_shifts.clinic_id IS 'Denormalized clinic reference for filtering';
COMMENT ON TABLE work_shifts IS 'IMPORTANT: WorkShift is for availability only, NOT linked to Appointment';
