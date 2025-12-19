package com.hustle.clinic.modules.patient.service;

import com.hustle.clinic.modules.patient.dto.*;
import com.hustle.clinic.modules.patient.entity.Patient;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Patient operations
 */
public interface PatientService {

    /**
     * Create a new patient with auto-generated medical record number
     * 
     * @param request Patient creation request
     * @return Created patient response
     */
    PatientResponse createPatient(CreatePatientRequest request);

    /**
     * Get patient by ID within clinic scope
     * 
     * @param id Patient ID
     * @param clinicId Clinic ID for scoping
     * @return Patient response
     */
    PatientResponse getPatientById(UUID id, UUID clinicId);

    /**
     * Get all patients for a clinic
     * 
     * @param clinicId Clinic ID
     * @return List of patients
     */
    List<PatientResponse> getPatientsByClinicId(UUID clinicId);

    /**
     * Search patients by keyword (name, MRN, phone)
     * 
     * @param keyword Search keyword
     * @param clinicId Clinic ID for scoping
     * @return List of matching patients
     */
    List<PatientResponse> searchPatients(String keyword, UUID clinicId);

    /**
     * Update patient information
     * 
     * @param id Patient ID
     * @param clinicId Clinic ID for scoping
     * @param request Update request
     * @return Updated patient response
     */
    PatientResponse updatePatient(UUID id, UUID clinicId, UpdatePatientRequest request);

    /**
     * Soft delete a patient
     * 
     * @param id Patient ID
     * @param clinicId Clinic ID for scoping
     */
    void deletePatient(UUID id, UUID clinicId);

    /**
     * Link a user to a patient
     * 
     * @param patientId Patient ID
     * @param request Link request with user ID and relation type
     * @return User-patient relationship response
     */
    UserPatientResponse linkUserToPatient(UUID patientId, LinkUserPatientRequest request);

    /**
     * Get all patients linked to a user
     * 
     * @param userId User ID
     * @return List of linked patients
     */
    List<UserPatientResponse> getPatientsByUserId(UUID userId);

    /**
     * Get patient entity by ID and clinic (for internal use)
     * 
     * @param id Patient ID
     * @param clinicId Clinic ID
     * @return Patient entity
     */
    Patient getPatientEntity(UUID id, UUID clinicId);
}
