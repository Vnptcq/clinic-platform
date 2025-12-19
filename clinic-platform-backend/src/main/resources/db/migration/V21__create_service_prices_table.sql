-- Phase 4.2: Service Prices
-- Price history with effective date ranges
-- CRITICAL: Implements price snapshot for billing accuracy

CREATE TABLE service_prices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    service_id UUID NOT NULL,
    price_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_service_price_service FOREIGN KEY (service_id) 
        REFERENCES service_catalogs(id),
    CONSTRAINT chk_amount_positive CHECK (amount >= 0)
);

-- Indexes
CREATE INDEX idx_service_prices_clinic ON service_prices(clinic_id);
CREATE INDEX idx_service_prices_service ON service_prices(service_id);
CREATE INDEX idx_service_prices_type ON service_prices(price_type);
CREATE INDEX idx_service_prices_effective_from ON service_prices(effective_from);
CREATE INDEX idx_service_prices_effective_to ON service_prices(effective_to);

-- Critical index for price lookup query
CREATE INDEX idx_service_prices_lookup 
    ON service_prices(clinic_id, service_id, price_type, effective_from, effective_to);

-- Comments
COMMENT ON TABLE service_prices IS 'Service price history with effective date ranges - Foundation for billing';
COMMENT ON COLUMN service_prices.price_type IS 'Type: BASE, INSURANCE, VIP';
COMMENT ON COLUMN service_prices.effective_from IS 'Price effective from this date (inclusive)';
COMMENT ON COLUMN service_prices.effective_to IS 'Price effective until this date (exclusive, NULL = no end date)';
COMMENT ON INDEX idx_service_prices_lookup IS 'Critical index for findEffectivePrice() query';
