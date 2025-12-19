package com.hustle.clinic.modules.prescription.service;

import com.hustle.clinic.modules.prescription.dto.AddPrescriptionItemRequest;
import com.hustle.clinic.modules.prescription.dto.CancelPrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.CreatePrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.PrescriptionItemResponse;
import com.hustle.clinic.modules.prescription.dto.PrescriptionResponse;
import com.hustle.clinic.modules.prescription.dto.UpdatePrescriptionItemRequest;

import java.util.UUID;

/**
 * Service interface for prescription operations
 * 
 * Handles prescription lifecycle with strict workflow validation
 */
public interface PrescriptionService {

    /**
     * Create new prescription for medical record
     * 
     * CRITICAL VALIDATIONS:
     * 1. MedicalRecord must NOT be finalized
     * 2. ONE prescription per medical_record_id
     * 3. prescribedBy must be Doctor role
     * 4. Each item's ServiceCatalog must have service_type = MEDICATION
     * 5. Each item automatically creates MedicalService with price snapshot
     * 6. Controlled medications require Doctor role
     * 
     * @param clinicId the clinic ID
     * @param medicalRecordId the medical record ID
     * @param prescribedBy the doctor ID who prescribed
     * @param request the prescription creation request
     * @return created prescription with items in DRAFT status
     */
    PrescriptionResponse createPrescription(UUID clinicId, UUID medicalRecordId,
                                           UUID prescribedBy, CreatePrescriptionRequest request);

    /**
     * Add medication item to existing prescription
     * 
     * VALIDATIONS:
     * - Prescription must be in DRAFT status
     * - ServiceCatalog.service_type must be MEDICATION
     * - Creates MedicalService with price snapshot
     * - Controlled medications require Doctor role
     * 
     * @param clinicId the clinic ID
     * @param prescriptionId the prescription ID
     * @param request the item request
     * @return created prescription item
     */
    PrescriptionItemResponse addPrescriptionItem(UUID clinicId, UUID prescriptionId,
                                                AddPrescriptionItemRequest request);

    /**
     * Update prescription item
     * 
     * Only allowed when prescription status = DRAFT
     * 
     * @param clinicId the clinic ID
     * @param itemId the prescription item ID
     * @param request the update request
     * @return updated prescription item
     */
    PrescriptionItemResponse updatePrescriptionItem(UUID clinicId, UUID itemId,
                                                   UpdatePrescriptionItemRequest request);

    /**
     * Delete prescription item
     * 
     * Only allowed when prescription status = DRAFT
     * 
     * @param clinicId the clinic ID
     * @param itemId the prescription item ID
     */
    void deletePrescriptionItem(UUID clinicId, UUID itemId);

    /**
     * Issue prescription (DRAFT → ISSUED)
     * 
     * CRITICAL:
     * - Transition: DRAFT → ISSUED
     * - After issuing, prescription content becomes IMMUTABLE
     * - issuedBy must be Doctor role
     * 
     * @param clinicId the clinic ID
     * @param prescriptionId the prescription ID
     * @param issuedBy the doctor ID who issued
     * @return issued prescription
     */
    PrescriptionResponse issuePrescription(UUID clinicId, UUID prescriptionId, UUID issuedBy);

    /**
     * Cancel prescription
     * 
     * Can only cancel before DISPENSED
     * Reason is REQUIRED
     * 
     * @param clinicId the clinic ID
     * @param prescriptionId the prescription ID
     * @param request the cancellation request with reason
     * @return cancelled prescription
     */
    PrescriptionResponse cancelPrescription(UUID clinicId, UUID prescriptionId,
                                           CancelPrescriptionRequest request);

    /**
     * Get prescription by ID
     * 
     * @param clinicId the clinic ID
     * @param prescriptionId the prescription ID
     * @return prescription with all items
     */
    PrescriptionResponse getPrescriptionById(UUID clinicId, UUID prescriptionId);

    /**
     * Get prescription by medical record ID
     * 
     * @param clinicId the clinic ID
     * @param medicalRecordId the medical record ID
     * @return prescription with all items, or null if not exists
     */
    PrescriptionResponse getPrescriptionByMedicalRecord(UUID clinicId, UUID medicalRecordId);
}
