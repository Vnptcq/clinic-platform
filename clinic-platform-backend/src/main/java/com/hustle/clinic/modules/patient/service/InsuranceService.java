package com.hustle.clinic.modules.patient.service;

import com.hustle.clinic.modules.patient.dto.CreateInsuranceRequest;
import com.hustle.clinic.modules.patient.dto.InsuranceResponse;
import com.hustle.clinic.modules.patient.dto.UpdateInsuranceRequest;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Insurance operations
 */
public interface InsuranceService {

    /**
     * Create a new insurance record for a patient
     * 
     * @param request Insurance creation request
     * @return Created insurance response
     */
    InsuranceResponse createInsurance(CreateInsuranceRequest request);

    /**
     * Get insurance by ID
     * 
     * @param id Insurance ID
     * @return Insurance response
     */
    InsuranceResponse getInsuranceById(UUID id);

    /**
     * Get all insurances for a patient
     * 
     * @param patientId Patient ID
     * @return List of insurances
     */
    List<InsuranceResponse> getInsurancesByPatientId(UUID patientId);

    /**
     * Get valid (non-expired) insurances for a patient
     * 
     * @param patientId Patient ID
     * @return List of valid insurances
     */
    List<InsuranceResponse> getValidInsurancesByPatientId(UUID patientId);

    /**
     * Get primary insurance for a patient
     * 
     * @param patientId Patient ID
     * @return Primary insurance response, or null if not found
     */
    InsuranceResponse getPrimaryInsuranceByPatientId(UUID patientId);

    /**
     * Update insurance information
     * 
     * @param id Insurance ID
     * @param request Update request
     * @return Updated insurance response
     */
    InsuranceResponse updateInsurance(UUID id, UpdateInsuranceRequest request);

    /**
     * Soft delete an insurance record
     * 
     * @param id Insurance ID
     */
    void deleteInsurance(UUID id);
}
