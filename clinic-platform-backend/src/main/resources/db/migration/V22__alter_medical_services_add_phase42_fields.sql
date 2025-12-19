-- Phase 4.2: Alter medical_services table
-- Add Phase 4.2 fields: service_catalog_id, unit_price, total_price
-- Deprecate old price field

-- Add new columns
ALTER TABLE medical_services
    ADD COLUMN service_catalog_id UUID,
    ADD COLUMN unit_price DECIMAL(12, 2),
    ADD COLUMN total_price DECIMAL(12, 2);

-- Add foreign key constraints
ALTER TABLE medical_services
    ADD CONSTRAINT fk_medical_services_service FOREIGN KEY (service_id)
        REFERENCES service_catalogs(id);

ALTER TABLE medical_services
    ADD CONSTRAINT fk_medical_service_catalog FOREIGN KEY (service_catalog_id)
        REFERENCES service_catalogs(id);

-- Add check constraints
ALTER TABLE medical_services
    ADD CONSTRAINT chk_unit_price_positive CHECK (unit_price IS NULL OR unit_price >= 0),
    ADD CONSTRAINT chk_total_price_positive CHECK (total_price IS NULL OR total_price >= 0);

-- Create index for service catalog lookups
CREATE INDEX idx_medical_services_catalog ON medical_services(service_catalog_id);

-- Comments
COMMENT ON COLUMN medical_services.service_catalog_id IS 'Reference to service catalog (Phase 4.2)';
COMMENT ON COLUMN medical_services.unit_price IS 'Price snapshot at time of service addition (immutable)';
COMMENT ON COLUMN medical_services.total_price IS 'Calculated: unit_price * quantity (immutable)';
COMMENT ON COLUMN medical_services.price IS 'DEPRECATED: Use unit_price instead (kept for backward compatibility)';
