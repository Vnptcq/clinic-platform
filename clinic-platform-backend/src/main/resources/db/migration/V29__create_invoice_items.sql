-- V29: Create invoice_items table
-- Phase 5.1: Billing Core

CREATE TABLE invoice_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id UUID NOT NULL,
    source_type VARCHAR(30) NOT NULL,
    source_id UUID NOT NULL,
    description TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(18, 2) NOT NULL,
    amount DECIMAL(18, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,

    -- Foreign key to invoices
    CONSTRAINT fk_invoice_item_invoice
        FOREIGN KEY (invoice_id)
        REFERENCES invoices(id),

    -- Check constraints
    CONSTRAINT chk_invoice_item_source_type
        CHECK (source_type IN ('MEDICAL_SERVICE', 'PRESCRIPTION')),

    CONSTRAINT chk_invoice_item_quantity_positive
        CHECK (quantity > 0),

    CONSTRAINT chk_invoice_item_unit_price_positive
        CHECK (unit_price >= 0),

    CONSTRAINT chk_invoice_item_amount_positive
        CHECK (amount >= 0)
);

-- Indexes for invoice_items
CREATE INDEX idx_invoice_items_invoice_id ON invoice_items(invoice_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_invoice_items_source ON invoice_items(source_type, source_id) WHERE deleted_at IS NULL;

-- Comments
COMMENT ON TABLE invoice_items IS 'Line items in invoices with price snapshots';
COMMENT ON COLUMN invoice_items.source_type IS 'MEDICAL_SERVICE (Phase 4.2) or PRESCRIPTION (Phase 4.4)';
COMMENT ON COLUMN invoice_items.source_id IS 'UUID of source entity (medical_services.id or prescription_items.id)';
COMMENT ON COLUMN invoice_items.description IS 'Human-readable snapshot (service name, medication details)';
COMMENT ON COLUMN invoice_items.quantity IS 'Number of units';
COMMENT ON COLUMN invoice_items.unit_price IS 'Price per unit (SNAPSHOT from MedicalService.total_price)';
COMMENT ON COLUMN invoice_items.amount IS 'Total = quantity × unit_price';
