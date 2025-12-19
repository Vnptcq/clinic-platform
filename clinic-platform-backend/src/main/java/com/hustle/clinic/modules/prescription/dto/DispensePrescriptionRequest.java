package com.hustle.clinic.modules.prescription.dto;

/**
 * DTO for dispensing a prescription
 * 
 * Pharmacist confirms medication was given to patient
 * Transitions prescription from ISSUED to DISPENSED (FINAL state)
 */
public record DispensePrescriptionRequest(
    // Currently empty - may add pharmacist notes in future
) {
}
