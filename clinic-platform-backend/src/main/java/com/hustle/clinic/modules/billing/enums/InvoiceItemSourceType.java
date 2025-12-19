package com.hustle.clinic.modules.billing.enums;

/**
 * Invoice Item Source Type
 * 
 * Identifies the origin of an invoice item:
 * - MEDICAL_SERVICE: From Phase 4.2 service catalog (procedures, consultations, diagnostics, lab tests)
 * - PRESCRIPTION: From Phase 4.4 prescription medications
 */
public enum InvoiceItemSourceType {
    /**
     * MEDICAL_SERVICE: Item from medical services
     * - Links to MedicalService entity (Phase 4.2)
     * - Includes: consultations, procedures, lab tests, imaging
     * - Price snapshot from MedicalService.total_price
     */
    MEDICAL_SERVICE,

    /**
     * PRESCRIPTION: Item from prescription medications
     * - Links to PrescriptionItem entity (Phase 4.4)
     * - Medications prescribed to patient
     * - Price snapshot from MedicalService (via PrescriptionItem.medical_service_id)
     */
    PRESCRIPTION;

    /**
     * Check if source is medical service
     */
    public boolean isMedicalService() {
        return this == MEDICAL_SERVICE;
    }

    /**
     * Check if source is prescription
     */
    public boolean isPrescription() {
        return this == PRESCRIPTION;
    }
}
