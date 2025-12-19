package com.hustle.clinic.modules.prescription.dto;

/**
 * DTO for issuing a prescription
 * 
 * Transitions prescription from DRAFT to ISSUED
 * After issuing, prescription content becomes IMMUTABLE
 */
public record IssuePrescriptionRequest(
    // Currently empty - may add digital signature fields in future
) {
}
