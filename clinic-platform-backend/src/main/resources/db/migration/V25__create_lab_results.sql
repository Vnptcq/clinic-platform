-- Phase 4.3: Lab Results
-- Create lab_results table for storing lab test results
-- 
-- Supports multiple result types: NUMERIC, TEXT, BOOLEAN
-- CRITICAL: Results are IMMUTABLE after verification by Doctor

CREATE TABLE lab_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lab_order_item_id UUID NOT NULL UNIQUE, -- One result per lab order item
    result_type VARCHAR(20) NOT NULL, -- LabResultType enum
    numeric_value DECIMAL(15,4), -- For numeric results (e.g., glucose level)
    text_value TEXT, -- For text results (e.g., "Negative", "Positive")
    boolean_value BOOLEAN, -- For boolean results (e.g., true/false)
    unit VARCHAR(50), -- Unit of measurement (e.g., "mg/dL", "mmol/L")
    reference_range VARCHAR(100), -- Normal range (e.g., "70-100 mg/dL")
    abnormal_flag BOOLEAN DEFAULT FALSE, -- True if result is out of normal range
    result_notes TEXT, -- Additional notes about the result
    entered_by UUID NOT NULL, -- Lab Tech who entered the result
    entered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verified_by UUID, -- Doctor who verified the result
    verified_at TIMESTAMP, -- When result was verified (IMMUTABLE after this)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_lab_result_lab_order_item FOREIGN KEY (lab_order_item_id)
        REFERENCES lab_order_items(id) ON DELETE CASCADE,
    
    -- Validation constraints
    CONSTRAINT chk_lab_result_type CHECK (result_type IN ('NUMERIC', 'TEXT', 'BOOLEAN')),
    
    -- Result type validation: Based on result_type, appropriate value field must be set
    CONSTRAINT chk_lab_result_numeric CHECK (
        (result_type = 'NUMERIC' AND numeric_value IS NOT NULL) OR
        (result_type != 'NUMERIC' AND numeric_value IS NULL)
    ),
    CONSTRAINT chk_lab_result_text CHECK (
        (result_type = 'TEXT' AND text_value IS NOT NULL) OR
        (result_type != 'TEXT' AND text_value IS NULL)
    ),
    CONSTRAINT chk_lab_result_boolean CHECK (
        (result_type = 'BOOLEAN' AND boolean_value IS NOT NULL) OR
        (result_type != 'BOOLEAN' AND boolean_value IS NULL)
    ),
    
    -- Verification logic: If verified_by is set, verified_at must be set
    CONSTRAINT chk_lab_result_verification CHECK (
        (verified_by IS NULL AND verified_at IS NULL) OR
        (verified_by IS NOT NULL AND verified_at IS NOT NULL)
    )
);

-- Indexes for common queries
CREATE INDEX idx_lab_results_lab_order_item ON lab_results(lab_order_item_id);
CREATE INDEX idx_lab_results_entered_by ON lab_results(entered_by);
CREATE INDEX idx_lab_results_verified_by ON lab_results(verified_by);
CREATE INDEX idx_lab_results_abnormal ON lab_results(abnormal_flag) WHERE abnormal_flag = TRUE;

-- Comments
COMMENT ON TABLE lab_results IS 'Phase 4.3: Lab test results with multi-format support (NUMERIC/TEXT/BOOLEAN)';
COMMENT ON COLUMN lab_results.result_type IS 'Type of result: NUMERIC, TEXT, or BOOLEAN';
COMMENT ON COLUMN lab_results.numeric_value IS 'Numeric result value (e.g., glucose: 95.5)';
COMMENT ON COLUMN lab_results.text_value IS 'Text result value (e.g., "Negative", "Positive")';
COMMENT ON COLUMN lab_results.boolean_value IS 'Boolean result value (e.g., true/false)';
COMMENT ON COLUMN lab_results.verified_by IS 'Doctor who verified the result. After verification, result is IMMUTABLE.';
COMMENT ON COLUMN lab_results.verified_at IS 'Timestamp when result was verified (FINAL state)';
COMMENT ON COLUMN lab_results.abnormal_flag IS 'True if result is out of reference range (for numeric results)';
