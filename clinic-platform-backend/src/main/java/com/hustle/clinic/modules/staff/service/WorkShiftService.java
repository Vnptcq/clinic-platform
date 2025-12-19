package com.hustle.clinic.modules.staff.service;

import com.hustle.clinic.modules.staff.dto.CreateWorkShiftRequest;
import com.hustle.clinic.modules.staff.dto.UpdateWorkShiftRequest;
import com.hustle.clinic.modules.staff.dto.WorkShiftResponse;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

/**
 * Service interface for work shift operations
 */
public interface WorkShiftService {
    
    /**
     * Create a new work shift
     * 
     * @param request Work shift creation data
     * @return Created work shift
     */
    WorkShiftResponse createWorkShift(CreateWorkShiftRequest request);
    
    /**
     * Get work shift by ID
     * 
     * @param id WorkShift UUID
     * @return Work shift data
     */
    WorkShiftResponse getWorkShiftById(UUID id);
    
    /**
     * Get all work shifts for a specific staff member
     * 
     * @param staffId Staff UUID
     * @return List of work shifts
     */
    List<WorkShiftResponse> getWorkShiftsByStaffId(UUID staffId);
    
    /**
     * Get work shifts for staff on a specific day
     * 
     * @param staffId Staff UUID
     * @param dayOfWeek Day of the week
     * @return List of work shifts
     */
    List<WorkShiftResponse> getWorkShiftsByStaffIdAndDay(UUID staffId, DayOfWeek dayOfWeek);
    
    /**
     * Get all work shifts for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of work shifts
     */
    List<WorkShiftResponse> getWorkShiftsByClinicId(UUID clinicId);
    
    /**
     * Update work shift information
     * 
     * @param id WorkShift UUID
     * @param request Update data
     * @return Updated work shift
     */
    WorkShiftResponse updateWorkShift(UUID id, UpdateWorkShiftRequest request);
    
    /**
     * Soft delete a work shift
     * 
     * @param id WorkShift UUID
     */
    void deleteWorkShift(UUID id);
}
