package com.hustle.clinic.modules.billing.dto;

/**
 * Request to issue an invoice
 * 
 * Workflow:
 * 1. Validates invoice is DRAFT
 * 2. Generates invoice_number
 * 3. Sets issued_at timestamp
 * 4. Sets issued_by from request header
 * 5. Transitions to ISSUED status
 * 6. Invoice becomes IMMUTABLE after issuing
 * 
 * Empty record - may add digital signature fields in future phases
 */
public record IssueInvoiceRequest() {
    // Empty for now
    // Future enhancements:
    // - Digital signature
    // - Payment terms
    // - Due date
}
