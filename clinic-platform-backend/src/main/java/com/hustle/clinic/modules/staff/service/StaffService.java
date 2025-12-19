package com.hustle.clinic.modules.staff.service;

import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.modules.staff.dto.*;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for staff operations
 */
public interface StaffService {
    
    /**
     * Create a new staff assignment
     * 
     * @param request Staff creation data
     * @return Created staff
     */
    StaffResponse createStaff(CreateStaffRequest request);
    
    /**
     * Create a new doctor
     * 
     * @param request Doctor creation data
     * @return Created doctor
     */
    DoctorResponse createDoctor(CreateDoctorRequest request);
    
    /**
     * Create a new nurse
     * 
     * @param request Nurse creation data
     * @return Created nurse
     */
    NurseResponse createNurse(CreateNurseRequest request);
    
    /**
     * Get staff by ID
     * 
     * @param id Staff UUID
     * @return Staff data
     */
    StaffResponse getStaffById(UUID id);
    
    /**
     * Get doctor by ID
     * 
     * @param id Doctor UUID
     * @return Doctor data
     */
    DoctorResponse getDoctorById(UUID id);
    
    /**
     * Get nurse by ID
     * 
     * @param id Nurse UUID
     * @return Nurse data
     */
    NurseResponse getNurseById(UUID id);
    
    /**
     * Get all staff for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of staff
     */
    List<StaffResponse> getStaffByClinicId(UUID clinicId);
    
    /**
     * Get all doctors for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of doctors
     */
    List<DoctorResponse> getDoctorsByClinicId(UUID clinicId);
    
    /**
     * Get all nurses for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of nurses
     */
    List<NurseResponse> getNursesByClinicId(UUID clinicId);
    
    /**
     * Update staff information
     * 
     * @param id Staff UUID
     * @param request Update data
     * @return Updated staff
     */
    StaffResponse updateStaff(UUID id, UpdateStaffRequest request);
    
    /**
     * Update staff employment status
     * 
     * @param id Staff UUID
     * @param status New employment status
     * @return Updated staff
     */
    StaffResponse updateStaffStatus(UUID id, EmploymentStatus status);
    
    /**
     * Soft delete a staff assignment
     * 
     * @param id Staff UUID
     */
    void deleteStaff(UUID id);
}
