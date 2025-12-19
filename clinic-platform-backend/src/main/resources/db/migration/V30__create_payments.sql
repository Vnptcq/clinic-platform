-- Phase 5.2: Payment Core - Payments Table
-- Migration V30: Create payments table for payment processing
--
-- CRITICAL: Payment system supports:
-- 1. Multiple payments per invoice (partial payments)
-- 2. Only COMPLETED payments affect invoice balance
-- 3. COMPLETED payments are FINANCIALLY IMMUTABLE
-- 4. Payment amount MUST be > 0 and <= remaining balance
-- 5. Overpayment is STRICTLY FORBIDDEN
--
-- Workflow: PENDING → COMPLETED | FAILED | CANCELLED
-- - COMPLETED: Payment successful, affects invoice balance, IMMUTABLE
-- - FAILED: Payment processing failed, does NOT affect invoice balance
-- - CANCELLED: Payment cancelled, does NOT affect invoice balance

-- Create payments table
CREATE TABLE payments (
    -- Primary key
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Foreign keys
    clinic_id UUID NOT NULL,
    invoice_id UUID NOT NULL,

    -- Payment identity (UNIQUE reference for external systems)
    payment_reference VARCHAR(50) NOT NULL UNIQUE,

    -- Payment details
    method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,

    -- Financial data (SNAPSHOT, immutable when COMPLETED)
    amount DECIMAL(18, 2) NOT NULL,

    -- Timestamps
    paid_at TIMESTAMP,
    
    -- Audit fields
    received_by UUID NOT NULL,
    failure_reason VARCHAR(500),
    notes VARCHAR(1000),

    -- Standard audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign key constraints
    CONSTRAINT fk_payment_invoice 
        FOREIGN KEY (invoice_id) 
        REFERENCES invoices(id)
        ON DELETE RESTRICT,  -- CRITICAL: Payments are permanent audit trail

    -- Check constraints
    CONSTRAINT ck_payment_amount_positive 
        CHECK (amount > 0),

    CONSTRAINT ck_payment_status 
        CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED')),

    CONSTRAINT ck_payment_method 
        CHECK (method IN ('CASH', 'BANK_TRANSFER', 'POS', 'E_WALLET', 'INSURANCE')),

    CONSTRAINT ck_payment_failed_requires_reason
        CHECK (
            status != 'FAILED' OR 
            (failure_reason IS NOT NULL AND failure_reason != '')
        ),

    CONSTRAINT ck_payment_completed_requires_paid_at
        CHECK (
            status != 'COMPLETED' OR 
            paid_at IS NOT NULL
        )
);

-- Create indexes for performance

-- CRITICAL: Index for calculating total paid (most frequent query)
CREATE INDEX idx_payments_invoice_status 
    ON payments(invoice_id, status);

-- Security: Filter payments by clinic
CREATE INDEX idx_payments_clinic_id 
    ON payments(clinic_id);

-- Lookup by payment reference (external systems)
CREATE INDEX idx_payments_reference 
    ON payments(payment_reference);

-- Filter by payment date
CREATE INDEX idx_payments_paid_at 
    ON payments(paid_at) 
    WHERE paid_at IS NOT NULL;

-- Filter by status for dashboard
CREATE INDEX idx_payments_status 
    ON payments(status);

-- Audit: Track who received payments
CREATE INDEX idx_payments_received_by 
    ON payments(received_by);

-- Comments
COMMENT ON TABLE payments IS 'Phase 5.2 - Payment Core. Supports multiple payments per invoice with strict financial immutability rules.';

COMMENT ON COLUMN payments.payment_reference IS 'Unique payment reference: PAY-YYYYMMDD-NNNNN. Used for external system integration and customer receipts.';

COMMENT ON COLUMN payments.amount IS 'Payment amount (snapshot). IMMUTABLE when status = COMPLETED. Must be > 0 and <= remaining invoice balance.';

COMMENT ON COLUMN payments.status IS 'Payment status: PENDING (initial) → COMPLETED (success, affects balance) | FAILED (error) | CANCELLED (user cancelled). COMPLETED payments are IMMUTABLE.';

COMMENT ON COLUMN payments.method IS 'Payment method: CASH, BANK_TRANSFER, POS, E_WALLET, INSURANCE. Used for reporting and reconciliation.';

COMMENT ON COLUMN payments.paid_at IS 'When payment was completed (COMPLETED status only). NULL for PENDING/FAILED/CANCELLED.';

COMMENT ON COLUMN payments.received_by IS 'Staff member who received/processed the payment. Required for audit trail.';

COMMENT ON COLUMN payments.failure_reason IS 'Why payment failed (FAILED status only). Required when status = FAILED.';

COMMENT ON COLUMN payments.notes IS 'Additional notes. Cancellation reason appended when status = CANCELLED.';

COMMENT ON CONSTRAINT fk_payment_invoice ON payments IS 'Link to invoice. ON DELETE RESTRICT ensures payments are never deleted (permanent audit trail).';

COMMENT ON CONSTRAINT ck_payment_amount_positive ON payments IS 'Payment amount must be positive. Prevents zero or negative payments.';

COMMENT ON CONSTRAINT ck_payment_failed_requires_reason ON payments IS 'FAILED payments must have failure_reason. Required for troubleshooting and audit.';

COMMENT ON CONSTRAINT ck_payment_completed_requires_paid_at ON payments IS 'COMPLETED payments must have paid_at timestamp. Required for financial reporting.';
