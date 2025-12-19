package com.hustle.clinic.modules.staff.dto;

import com.hustle.clinic.common.enums.EmploymentStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Request DTO for updating staff information
 * All fields are optional - only provided fields will be updated
 * 
 * @param departmentId Department UUID (optional)
 * @param employeeId Employee ID (optional)
 * @param jobTitle Job title (optional)
 * @param employmentStatus Employment status (optional)
 * @param terminationDate Termination date (optional)
 */
public record UpdateStaffRequest(
    java.util.UUID departmentId,
    
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    String employeeId,
    
    @Size(max = 200, message = "Job title must not exceed 200 characters")
    String jobTitle,
    
    EmploymentStatus employmentStatus,
    
    LocalDate terminationDate
) {}
