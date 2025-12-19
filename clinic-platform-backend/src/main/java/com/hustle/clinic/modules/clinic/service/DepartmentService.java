package com.hustle.clinic.modules.clinic.service;

import com.hustle.clinic.modules.clinic.dto.CreateDepartmentRequest;
import com.hustle.clinic.modules.clinic.dto.DepartmentResponse;
import com.hustle.clinic.modules.clinic.dto.UpdateDepartmentRequest;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for department operations
 */
public interface DepartmentService {
    
    /**
     * Create a new department
     * 
     * @param request Department creation data
     * @return Created department
     */
    DepartmentResponse createDepartment(CreateDepartmentRequest request);
    
    /**
     * Get department by ID
     * 
     * @param id Department UUID
     * @return Department data
     */
    DepartmentResponse getDepartmentById(UUID id);
    
    /**
     * Get all departments for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of departments
     */
    List<DepartmentResponse> getDepartmentsByClinicId(UUID clinicId);
    
    /**
     * Update department information
     * 
     * @param id Department UUID
     * @param request Update data
     * @return Updated department
     */
    DepartmentResponse updateDepartment(UUID id, UpdateDepartmentRequest request);
    
    /**
     * Soft delete a department
     * 
     * @param id Department UUID
     */
    void deleteDepartment(UUID id);
}
