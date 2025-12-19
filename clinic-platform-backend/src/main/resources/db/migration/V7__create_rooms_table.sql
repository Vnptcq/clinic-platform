-- V7: Create rooms table
CREATE TABLE rooms (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    room_number VARCHAR(50) NOT NULL,
    department_id UUID NOT NULL,
    clinic_id UUID NOT NULL,
    description VARCHAR(500),
    capacity INTEGER,
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(255),
    updated_at TIMESTAMP,
    updated_by VARCHAR(255),
    deleted_at TIMESTAMP,
    CONSTRAINT fk_room_department FOREIGN KEY (department_id) REFERENCES departments(id),
    CONSTRAINT fk_room_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id),
    CONSTRAINT uk_room_number_dept UNIQUE (room_number, department_id)
);

-- Create indexes
CREATE INDEX idx_room_dept ON rooms(department_id);
CREATE INDEX idx_room_clinic ON rooms(clinic_id);
CREATE INDEX idx_room_number ON rooms(room_number);

-- Add comments
COMMENT ON TABLE rooms IS 'Rooms within departments for appointments and examinations';
COMMENT ON COLUMN rooms.room_number IS 'Room number (unique per department)';
COMMENT ON COLUMN rooms.clinic_id IS 'Denormalized clinic reference for query performance';
