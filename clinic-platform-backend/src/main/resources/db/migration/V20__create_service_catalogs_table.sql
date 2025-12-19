-- Phase 4.2: Service Catalogs
-- Master catalog of all medical services

CREATE TABLE service_catalogs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    category_id UUID NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    unit VARCHAR(50),
    is_controlled BOOLEAN NOT NULL DEFAULT false,
    requires_doctor BOOLEAN NOT NULL DEFAULT false,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_service_catalog_category FOREIGN KEY (category_id) 
        REFERENCES service_categories(id)
);

-- Indexes
CREATE INDEX idx_service_catalogs_clinic ON service_catalogs(clinic_id);
CREATE INDEX idx_service_catalogs_category ON service_catalogs(category_id);
CREATE INDEX idx_service_catalogs_status ON service_catalogs(status);
CREATE INDEX idx_service_catalogs_code ON service_catalogs(code);
CREATE INDEX idx_service_catalogs_controlled ON service_catalogs(is_controlled);

-- Comments
COMMENT ON TABLE service_catalogs IS 'Master catalog of all medical services';
COMMENT ON COLUMN service_catalogs.code IS 'Unique service code';
COMMENT ON COLUMN service_catalogs.is_controlled IS 'If true, only Doctor can prescribe (RBAC)';
COMMENT ON COLUMN service_catalogs.requires_doctor IS 'If true, requires doctor authorization';
COMMENT ON COLUMN service_catalogs.status IS 'Status: ACTIVE, INACTIVE';
