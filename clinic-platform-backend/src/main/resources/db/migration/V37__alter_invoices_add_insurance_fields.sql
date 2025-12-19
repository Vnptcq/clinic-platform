-- V36: Alter invoices table - add insurance fields
ALTER TABLE invoices 
    ADD COLUMN insurance_amount DECIMAL(18, 2),
    ADD COLUMN patient_pay_amount DECIMAL(18, 2);

-- Constraints
ALTER TABLE invoices 
    ADD CONSTRAINT chk_invoice_insurance_amounts CHECK (
        (insurance_amount IS NULL AND patient_pay_amount IS NULL) OR
        (insurance_amount IS NOT NULL AND patient_pay_amount IS NOT NULL)
    );

ALTER TABLE invoices 
    ADD CONSTRAINT chk_invoice_insurance_balance CHECK (
        insurance_amount IS NULL OR 
        total_amount = insurance_amount + patient_pay_amount
    );

-- Comments
COMMENT ON COLUMN invoices.insurance_amount IS 'Amount covered by insurance (set when claim APPROVED, NULL before claim)';
COMMENT ON COLUMN invoices.patient_pay_amount IS 'Amount patient must pay (set when claim APPROVED, NULL before claim)';
COMMENT ON CONSTRAINT chk_invoice_insurance_amounts ON invoices IS 'Both insurance fields must be NULL or both NOT NULL';
COMMENT ON CONSTRAINT chk_invoice_insurance_balance ON invoices IS 'Formula when claim approved: total = insurance + patient_pay';
