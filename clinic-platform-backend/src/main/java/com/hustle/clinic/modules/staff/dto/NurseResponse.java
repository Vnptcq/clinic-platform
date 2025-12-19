package com.hustle.clinic.modules.staff.dto;

import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.common.enums.StaffType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for nurse data
 * Extends staff information with nurse-specific fields
 * 
 * @param id Staff UUID
 * @param userId User UUID
 * @param username Username
 * @param clinicId Clinic UUID
 * @param clinicName Clinic name
 * @param departmentId Department UUID (nullable)
 * @param departmentName Department name (nullable)
 * @param staffType Staff type (always NURSE)
 * @param employmentStatus Employment status
 * @param employeeId Employee ID
 * @param jobTitle Job title
 * @param hireDate Hire date
 * @param terminationDate Termination date
 * @param certification Nursing certification
 * @param level Nursing level
 * @param specialization Specialized nursing area
 * @param createdAt Creation timestamp
 * @param updatedAt Last update timestamp
 */
public record NurseResponse(
    UUID id,
    UUID userId,
    String username,
    UUID clinicId,
    String clinicName,
    UUID departmentId,
    String departmentName,
    StaffType staffType,
    EmploymentStatus employmentStatus,
    String employeeId,
    String jobTitle,
    LocalDate hireDate,
    LocalDate terminationDate,
    String certification,
    String level,
    String specialization,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
