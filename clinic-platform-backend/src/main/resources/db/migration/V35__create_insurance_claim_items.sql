-- V34: Create insurance_claim_items table
CREATE TABLE insurance_claim_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL,
    invoice_item_id UUID NOT NULL,
    service_catalog_id UUID NOT NULL,
    covered_amount DECIMAL(18, 2) NOT NULL,
    coverage_applied TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_claim_item_claim FOREIGN KEY (claim_id) REFERENCES insurance_claims(id) ON DELETE CASCADE,
    CONSTRAINT fk_claim_item_invoice_item FOREIGN KEY (invoice_item_id) REFERENCES invoice_items(id),
    CONSTRAINT fk_claim_item_service_catalog FOREIGN KEY (service_catalog_id) REFERENCES service_catalogs(id),
    CONSTRAINT chk_claim_item_amount CHECK (covered_amount >= 0)
);

-- Indexes
CREATE INDEX idx_insurance_claim_items_claim ON insurance_claim_items(claim_id);
CREATE INDEX idx_insurance_claim_items_invoice_item ON insurance_claim_items(invoice_item_id);

-- Comments
COMMENT ON TABLE insurance_claim_items IS 'Insurance coverage breakdown per invoice item';
COMMENT ON COLUMN insurance_claim_items.covered_amount IS 'Amount covered for this item (calculated via InsuranceCoverage.calculateCoveredAmount)';
COMMENT ON COLUMN insurance_claim_items.coverage_applied IS 'Description of coverage applied (e.g., "80% coverage, max 1,000,000")';
COMMENT ON COLUMN insurance_claim_items.service_catalog_id IS 'Snapshot of service catalog (coverage based on catalog, not medical service instance)';
