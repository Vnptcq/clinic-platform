-- Phase 4.3: Lab Order Management
-- Create lab_orders table for laboratory test orders
-- 
-- WORKFLOW: CREATED → COLLECTED → PROCESSING → COMPLETED → VERIFIED
-- After VERIFIED: Order becomes IMMUTABLE

CREATE TABLE lab_orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinic_id UUID NOT NULL,
    medical_record_id UUID NOT NULL,
    ordered_by UUID NOT NULL, -- Doctor who ordered the tests
    status VARCHAR(20) NOT NULL, -- LabOrderStatus enum: CREATED, COLLECTED, PROCESSING, COMPLETED, VERIFIED
    verified_by UUID, -- Doctor who verified (when status = VERIFIED)
    verified_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_lab_order_clinic FOREIGN KEY (clinic_id) 
        REFERENCES clinics(id) ON DELETE CASCADE,
    CONSTRAINT fk_lab_order_medical_record FOREIGN KEY (medical_record_id) 
        REFERENCES medical_records(id) ON DELETE CASCADE,
    
    -- Validation constraints
    CONSTRAINT chk_lab_order_status CHECK (status IN (
        'CREATED', 'COLLECTED', 'PROCESSING', 'COMPLETED', 'VERIFIED'
    )),
    
    -- Verification logic: If verified_by is set, verified_at must be set
    CONSTRAINT chk_lab_order_verification CHECK (
        (verified_by IS NULL AND verified_at IS NULL) OR
        (verified_by IS NOT NULL AND verified_at IS NOT NULL)
    )
);

-- Indexes for common queries
CREATE INDEX idx_lab_orders_clinic ON lab_orders(clinic_id);
CREATE INDEX idx_lab_orders_medical_record ON lab_orders(medical_record_id, clinic_id);
CREATE INDEX idx_lab_orders_status ON lab_orders(clinic_id, status);
CREATE INDEX idx_lab_orders_ordered_by ON lab_orders(clinic_id, ordered_by);
CREATE INDEX idx_lab_orders_created_at ON lab_orders(created_at DESC);

-- Comments
COMMENT ON TABLE lab_orders IS 'Phase 4.3: Laboratory test orders with strict workflow';
COMMENT ON COLUMN lab_orders.status IS 'Workflow status: CREATED → COLLECTED → PROCESSING → COMPLETED → VERIFIED';
COMMENT ON COLUMN lab_orders.verified_by IS 'Doctor who verified the order (status = VERIFIED). After verification, order is IMMUTABLE.';
COMMENT ON COLUMN lab_orders.verified_at IS 'Timestamp when order was verified (FINAL state)';
