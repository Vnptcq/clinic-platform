package com.hustle.clinic.modules.staff.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a nurse
 * 
 * @param userId User UUID (required)
 * @param clinicId Clinic UUID (required)
 * @param departmentId Department UUID (optional)
 * @param employeeId Employee ID (optional)
 * @param jobTitle Job title (optional)
 * @param hireDate Hire date (optional)
 * @param certification Nursing certification (optional)
 * @param level Nursing level (optional)
 * @param specialization Specialized nursing area (optional)
 */
public record CreateNurseRequest(
    @NotNull(message = "User ID is required")
    UUID userId,
    
    @NotNull(message = "Clinic ID is required")
    UUID clinicId,
    
    UUID departmentId,
    
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    String employeeId,
    
    @Size(max = 200, message = "Job title must not exceed 200 characters")
    String jobTitle,
    
    LocalDate hireDate,
    
    @Size(max = 100, message = "Certification must not exceed 100 characters")
    String certification,
    
    @Size(max = 50, message = "Level must not exceed 50 characters")
    String level,
    
    @Size(max = 200, message = "Specialization must not exceed 200 characters")
    String specialization
) {}
