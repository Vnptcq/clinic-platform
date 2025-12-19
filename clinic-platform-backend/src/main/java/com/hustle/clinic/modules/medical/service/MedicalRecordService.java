package com.hustle.clinic.modules.medical.service;

import com.hustle.clinic.modules.medical.dto.*;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for medical record operations
 */
public interface MedicalRecordService {

    /**
     * Create a new medical record
     * Validates that appointment is COMPLETED before creation
     */
    MedicalRecordResponse createMedicalRecord(UUID clinicId, UUID doctorId, CreateMedicalRecordRequest request);

    /**
     * Update an existing medical record
     * Only works when is_finalized = false
     */
    MedicalRecordResponse updateMedicalRecord(UUID clinicId, UUID id, UUID userId, UpdateMedicalRecordRequest request);

    /**
     * Finalize a medical record
     * Generates SHA-256 hash and sets is_finalized = true
     * After this, no updates are allowed
     */
    MedicalRecordResponse finalizeMedicalRecord(UUID clinicId, UUID id, UUID userId);

    /**
     * Get medical record by ID
     * Verifies hash for finalized records
     */
    MedicalRecordResponse getMedicalRecordById(UUID clinicId, UUID id);

    /**
     * Get all medical records for a patient
     */
    List<MedicalRecordResponse> getMedicalRecordsByPatient(UUID clinicId, UUID patientId);

    /**
     * Get all medical records by doctor
     */
    List<MedicalRecordResponse> getMedicalRecordsByDoctor(UUID clinicId, UUID doctorId);

    /**
     * Phase 4.2: Service management moved to MedicalServiceService
     * Use MedicalServiceService for service operations with price snapshot
     */

    /**
     * Add an attachment to a medical record
     * Only works when is_finalized = false
     */
    MedicalAttachmentResponse addAttachmentToRecord(UUID clinicId, UUID medicalRecordId, AddMedicalAttachmentRequest request);

    /**
     * Get all attachments for a medical record
     */
    List<MedicalAttachmentResponse> getAttachmentsForRecord(UUID clinicId, UUID medicalRecordId);

    /**
     * Soft delete a medical record
     * Only works when is_finalized = false
     */
    void deleteMedicalRecord(UUID clinicId, UUID id, UUID userId);
}
