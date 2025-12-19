-- V27: Create prescription_items table
-- Phase 4.4: Prescription & Medication

CREATE TABLE prescription_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    prescription_id UUID NOT NULL,
    service_catalog_id UUID NOT NULL,
    medical_service_id UUID NOT NULL,
    dosage VARCHAR(255) NOT NULL,
    frequency VARCHAR(255) NOT NULL,
    duration_days INTEGER NOT NULL,
    quantity INTEGER NOT NULL,
    notes TEXT,
    is_dispensed BOOLEAN NOT NULL DEFAULT FALSE,
    dispensed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,

    -- Foreign keys
    CONSTRAINT fk_prescription_item_prescription
        FOREIGN KEY (prescription_id)
        REFERENCES prescriptions(id),

    CONSTRAINT fk_prescription_item_service_catalog
        FOREIGN KEY (service_catalog_id)
        REFERENCES service_catalog(id),

    CONSTRAINT fk_prescription_item_medical_service
        FOREIGN KEY (medical_service_id)
        REFERENCES medical_services(id),

    -- Check constraints
    CONSTRAINT chk_prescription_item_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_prescription_item_duration
        CHECK (duration_days > 0),

    -- Dispensed items must have dispensed_at
    CONSTRAINT chk_prescription_item_dispensed_at
        CHECK (
            (is_dispensed = TRUE AND dispensed_at IS NOT NULL) OR
            (is_dispensed = FALSE)
        )
);

-- Indexes for prescription_items
CREATE INDEX idx_prescription_items_prescription_id ON prescription_items(prescription_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescription_items_service_catalog_id ON prescription_items(service_catalog_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescription_items_medical_service_id ON prescription_items(medical_service_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_prescription_items_is_dispensed ON prescription_items(is_dispensed) WHERE deleted_at IS NULL;

-- Comments
COMMENT ON TABLE prescription_items IS 'Medication items in a prescription with instructions';
COMMENT ON COLUMN prescription_items.service_catalog_id IS 'Link to MEDICATION type service in catalog';
COMMENT ON COLUMN prescription_items.medical_service_id IS 'Link to medical service for price snapshot (Phase 4.2)';
COMMENT ON COLUMN prescription_items.dosage IS 'Medication dosage (e.g., "500mg")';
COMMENT ON COLUMN prescription_items.frequency IS 'Frequency of administration (e.g., "2 times per day")';
COMMENT ON COLUMN prescription_items.duration_days IS 'Duration of treatment in days';
COMMENT ON COLUMN prescription_items.quantity IS 'Total quantity to dispense';
COMMENT ON COLUMN prescription_items.notes IS 'Additional instructions for patient/pharmacist';
COMMENT ON COLUMN prescription_items.is_dispensed IS 'Whether medication has been dispensed to patient';
COMMENT ON COLUMN prescription_items.dispensed_at IS 'When medication was dispensed';
