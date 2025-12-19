package com.hustle.clinic.modules.staff.dto;

import com.hustle.clinic.common.enums.StaffType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Base request DTO for creating staff
 * 
 * @param userId User UUID (required)
 * @param clinicId Clinic UUID (required)
 * @param departmentId Department UUID (optional)
 * @param staffType Staff type (required)
 * @param employeeId Employee ID (optional, max 50 characters)
 * @param jobTitle Job title (optional, max 200 characters)
 * @param hireDate Hire date (optional)
 */
public record CreateStaffRequest(
    @NotNull(message = "User ID is required")
    UUID userId,
    
    @NotNull(message = "Clinic ID is required")
    UUID clinicId,
    
    UUID departmentId,
    
    @NotNull(message = "Staff type is required")
    StaffType staffType,
    
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    String employeeId,
    
    @Size(max = 200, message = "Job title must not exceed 200 characters")
    String jobTitle,
    
    LocalDate hireDate
) {}
