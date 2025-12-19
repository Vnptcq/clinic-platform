package com.hustle.clinic.modules.billing.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

/**
 * Request to create a new invoice
 * 
 * Workflow:
 * 1. Validates appointment exists and is COMPLETED
 * 2. Validates medical record is finalized
 * 3. Collects MedicalServices and PrescriptionItems
 * 4. Creates invoice with DRAFT status
 * 5. Generates invoice items with price snapshots
 * 
 * @param appointmentId - Appointment to generate invoice for (MUST be COMPLETED)
 */
public record CreateInvoiceRequest(
    @NotNull(message = "Appointment ID is required")
    UUID appointmentId
) {
    // No additional fields - invoice is automatically generated from appointment data
    // Tax, discount, insurance will be calculated by service layer
}
