-- Phase 4.2: Service Categories
-- Categories for organizing services by type

CREATE TABLE service_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    service_type VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_service_categories_clinic ON service_categories(clinic_id);
CREATE INDEX idx_service_categories_type ON service_categories(service_type);
CREATE INDEX idx_service_categories_active ON service_categories(is_active);
CREATE INDEX idx_service_categories_code ON service_categories(code);

-- Comments
COMMENT ON TABLE service_categories IS 'Service categories for organizing medical services';
COMMENT ON COLUMN service_categories.code IS 'Unique category code';
COMMENT ON COLUMN service_categories.service_type IS 'Type: CONSULTATION, LAB, IMAGING, PROCEDURE, MEDICATION';
