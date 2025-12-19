package com.hustle.clinic.modules.staff.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a doctor
 * 
 * @param userId User UUID (required)
 * @param clinicId Clinic UUID (required)
 * @param departmentId Department UUID (optional)
 * @param employeeId Employee ID (optional)
 * @param jobTitle Job title (optional)
 * @param hireDate Hire date (optional)
 * @param licenseNumber Medical license number (optional)
 * @param specialization Medical specialization (optional)
 * @param yearsOfExperience Years of experience (optional, minimum 0)
 * @param education Education background (optional)
 */
public record CreateDoctorRequest(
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
    
    @Size(max = 100, message = "License number must not exceed 100 characters")
    String licenseNumber,
    
    @Size(max = 200, message = "Specialization must not exceed 200 characters")
    String specialization,
    
    @Min(value = 0, message = "Years of experience must be at least 0")
    Integer yearsOfExperience,
    
    @Size(max = 500, message = "Education must not exceed 500 characters")
    String education
) {}
