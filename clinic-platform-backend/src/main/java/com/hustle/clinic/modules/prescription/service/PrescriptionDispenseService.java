package com.hustle.clinic.modules.prescription.service;

import com.hustle.clinic.modules.prescription.dto.PrescriptionResponse;

import java.util.UUID;

/**
 * Service interface for prescription dispensing operations
 * 
 * Handles pharmacy workflow for medication dispensing
 */
public interface PrescriptionDispenseService {

    /**
     * Dispense prescription (ISSUED → DISPENSED)
     * 
     * CRITICAL:
     * - Transition: ISSUED → DISPENSED (FINAL state)
     * - Marks all prescription items as dispensed
     * - dispensedBy typically Pharmacist role
     * - After dispensing, prescription is in FINAL state (IMMUTABLE)
     * 
     * @param clinicId the clinic ID
     * @param prescriptionId the prescription ID
     * @param dispensedBy the pharmacist ID who dispensed
     * @return dispensed prescription
     */
    PrescriptionResponse dispensePrescription(UUID clinicId, UUID prescriptionId, UUID dispensedBy);

    /**
     * Get all prescriptions ready for dispensing (status = ISSUED)
     * 
     * @param clinicId the clinic ID
     * @return list of prescriptions with ISSUED status
     */
    java.util.List<PrescriptionResponse> getPrescriptionsReadyForDispensing(UUID clinicId);
}
