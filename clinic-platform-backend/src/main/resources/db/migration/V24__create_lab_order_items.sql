-- Phase 4.3: Lab Order Items
-- Create lab_order_items table for individual lab tests within an order
-- 
-- Each item represents ONE lab test linked to ServiceCatalog (LAB type)
-- Each item creates MedicalService with price snapshot (Phase 4.2 integration)

CREATE TABLE lab_order_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lab_order_id UUID NOT NULL,
    service_catalog_id UUID NOT NULL, -- MUST be service_type = LAB
    medical_service_id UUID NOT NULL, -- Link to price snapshot (MedicalService)
    sample_type VARCHAR(100), -- e.g., "Blood", "Urine", "Tissue"
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL', -- LabPriority enum
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- LabTestStatus enum
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_lab_order_item_lab_order FOREIGN KEY (lab_order_id)
        REFERENCES lab_orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_lab_order_item_service_catalog FOREIGN KEY (service_catalog_id)
        REFERENCES service_catalog(id) ON DELETE RESTRICT,
    CONSTRAINT fk_lab_order_item_medical_service FOREIGN KEY (medical_service_id)
        REFERENCES medical_services(id) ON DELETE RESTRICT,
    
    -- Validation constraints
    CONSTRAINT chk_lab_order_item_priority CHECK (priority IN ('NORMAL', 'URGENT')),
    CONSTRAINT chk_lab_order_item_status CHECK (status IN (
        'PENDING', 'COLLECTED', 'PROCESSING', 'COMPLETED'
    ))
);

-- Indexes for common queries
CREATE INDEX idx_lab_order_items_lab_order ON lab_order_items(lab_order_id);
CREATE INDEX idx_lab_order_items_status ON lab_order_items(lab_order_id, status);
CREATE INDEX idx_lab_order_items_service ON lab_order_items(service_catalog_id);
CREATE INDEX idx_lab_order_items_medical_service ON lab_order_items(medical_service_id);

-- Comments
COMMENT ON TABLE lab_order_items IS 'Phase 4.3: Individual lab tests within a lab order';
COMMENT ON COLUMN lab_order_items.service_catalog_id IS 'ServiceCatalog with service_type = LAB';
COMMENT ON COLUMN lab_order_items.medical_service_id IS 'Link to MedicalService with price snapshot (Phase 4.2 integration)';
COMMENT ON COLUMN lab_order_items.status IS 'Test status: PENDING → COLLECTED → PROCESSING → COMPLETED';
COMMENT ON COLUMN lab_order_items.priority IS 'Test priority: NORMAL or URGENT';
