package com.hustle.clinic.modules.clinic.service;

import java.util.List;
import java.util.UUID;

import com.hustle.clinic.modules.clinic.dto.ClinicResponse;
import com.hustle.clinic.modules.clinic.dto.CreateClinicRequest;
import com.hustle.clinic.modules.clinic.dto.UpdateClinicRequest;

/**
 * Service interface for clinic operations
 */
public interface ClinicService {
    
    /**
     * Create a new clinic
     * 
     * @param request Clinic creation data
     * @return Created clinic
     */
    ClinicResponse createClinic(CreateClinicRequest request);
    
    /**
     * Get clinic by ID
     * 
     * @param id Clinic UUID
     * @return Clinic data
     */
    ClinicResponse getClinicById(UUID id);
    
    /**
     * Get clinic by code
     * 
     * @param code Clinic code
     * @return Clinic data
     */
    ClinicResponse getClinicByCode(String code);
    
    /**
     * Get all clinics
     * 
     * @return List of all clinics
     */
    List<ClinicResponse> getAllClinics();
    
    /**
     * Update clinic information
     * 
     * @param id Clinic UUID
     * @param request Update data
     * @return Updated clinic
     */
    ClinicResponse updateClinic(UUID id, UpdateClinicRequest request);
    
    /**
     * Soft delete a clinic
     * 
     * @param id Clinic UUID
     */
    void deleteClinic(UUID id);
}
