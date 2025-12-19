-- Migration: Create medical_services table
-- Links performed services to medical records

CREATE TABLE medical_services (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    medical_record_id UUID NOT NULL,
    service_id UUID NOT NULL,
    performer_id UUID,
    
    -- Service details
    quantity INTEGER NOT NULL DEFAULT 1,
    price DECIMAL(10, 2) NOT NULL,
    notes TEXT,
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    deleted_at TIMESTAMP,
    deleted_by UUID,
    
    CONSTRAINT fk_medical_services_record FOREIGN KEY (medical_record_id) REFERENCES medical_records(id),
    -- Note: FK to service_catalogs will be added in V22
    CONSTRAINT fk_medical_services_performer FOREIGN KEY (performer_id) REFERENCES staff(id)
);

-- Indexes
CREATE INDEX idx_medical_services_record_id ON medical_services(medical_record_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_services_service_id ON medical_services(service_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_services_performer_id ON medical_services(performer_id) WHERE deleted_at IS NULL;

-- Comments
COMMENT ON TABLE medical_services IS 'Services performed and recorded in medical records';
COMMENT ON COLUMN medical_services.performer_id IS 'Staff member who performed the service (optional)';
