-- V15: Create queues table
-- This table stores patient queue after check-in with sequential daily numbering

CREATE TABLE queues (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    appointment_id UUID NOT NULL UNIQUE,
    queue_date DATE NOT NULL,
    queue_number INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    called_at TIMESTAMP,
    serving_started_at TIMESTAMP,
    completed_at TIMESTAMP,
    skipped_at TIMESTAMP,
    notes TEXT,
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_queues_queue_number CHECK (queue_number > 0),
    CONSTRAINT chk_queues_status CHECK (
        status IN ('WAITING', 'CALLED', 'SERVING', 'COMPLETED', 'SKIPPED')
    ),
    
    -- Foreign keys
    CONSTRAINT fk_queues_clinic FOREIGN KEY (clinic_id) REFERENCES clinics(id) ON DELETE CASCADE,
    CONSTRAINT fk_queues_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE,
    
    -- Unique constraint: queue_number must be unique per clinic per date
    CONSTRAINT uq_queues_clinic_date_number UNIQUE (clinic_id, queue_date, queue_number)
);

-- Indexes for performance
CREATE INDEX idx_queues_clinic_id ON queues(clinic_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_queues_appointment_id ON queues(appointment_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_queues_date ON queues(queue_date) WHERE deleted_at IS NULL;
CREATE INDEX idx_queues_status ON queues(status) WHERE deleted_at IS NULL;

-- Composite index for daily queue queries
CREATE INDEX idx_queues_clinic_date_status ON queues(
    clinic_id, 
    queue_date, 
    status
) WHERE deleted_at IS NULL;

-- Index for sequential number generation
CREATE INDEX idx_queues_clinic_date_number ON queues(
    clinic_id, 
    queue_date, 
    queue_number
) WHERE deleted_at IS NULL;

-- Comment on table
COMMENT ON TABLE queues IS 'Stores patient queue entries after check-in with sequential daily numbering';
COMMENT ON COLUMN queues.status IS 'Status values: WAITING, CALLED, SERVING, COMPLETED, SKIPPED';
COMMENT ON COLUMN queues.queue_number IS 'Sequential number per day per clinic, resets daily (1, 2, 3, ...)';
COMMENT ON COLUMN queues.queue_date IS 'Date of the queue, allows for sequential numbering per day';
COMMENT ON CONSTRAINT uq_queues_clinic_date_number ON queues IS 'Ensures queue numbers are unique per clinic per day';
