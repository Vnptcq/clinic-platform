-- V32: Create insurance_coverages table
CREATE TABLE insurance_coverages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL,
    service_catalog_id UUID NOT NULL,
    coverage_type VARCHAR(50) NOT NULL,
    coverage_value DECIMAL(18, 2) NOT NULL,
    max_amount_per_service DECIMAL(18, 2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_coverage_policy FOREIGN KEY (policy_id) REFERENCES insurance_policies(id) ON DELETE CASCADE,
    CONSTRAINT fk_coverage_service_catalog FOREIGN KEY (service_catalog_id) REFERENCES service_catalogs(id),
    CONSTRAINT chk_coverage_type CHECK (coverage_type IN ('PERCENTAGE', 'FIXED_AMOUNT')),
    CONSTRAINT chk_coverage_value CHECK (coverage_value > 0),
    CONSTRAINT chk_max_amount CHECK (max_amount_per_service IS NULL OR max_amount_per_service > 0)
);

-- Indexes
CREATE INDEX idx_insurance_coverages_policy ON insurance_coverages(policy_id);
CREATE INDEX idx_insurance_coverages_service ON insurance_coverages(service_catalog_id);
CREATE INDEX idx_insurance_coverages_lookup ON insurance_coverages(policy_id, service_catalog_id);

-- Comments
COMMENT ON TABLE insurance_coverages IS 'Insurance coverage rules per service catalog';
COMMENT ON COLUMN insurance_coverages.coverage_type IS 'PERCENTAGE (0-100%) or FIXED_AMOUNT';
COMMENT ON COLUMN insurance_coverages.coverage_value IS 'For PERCENTAGE: percentage (0-100), for FIXED_AMOUNT: fixed amount';
COMMENT ON COLUMN insurance_coverages.max_amount_per_service IS 'Maximum coverage per service (ceiling), NULL = no limit';
