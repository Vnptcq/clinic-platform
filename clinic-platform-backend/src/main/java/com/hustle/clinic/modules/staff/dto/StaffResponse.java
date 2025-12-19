package com.hustle.clinic.modules.staff.dto;

import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.common.enums.StaffType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for staff data
 * 
 * @param id Staff UUID
 * @param userId User UUID
 * @param username Username
 * @param clinicId Clinic UUID
 * @param clinicName Clinic name
 * @param departmentId Department UUID (nullable)
 * @param departmentName Department name (nullable)
 * @param staffType Staff type
 * @param employmentStatus Employment status
 * @param employeeId Employee ID
 * @param jobTitle Job title
 * @param hireDate Hire date
 * @param terminationDate Termination date
 * @param createdAt Creation timestamp
 * @param updatedAt Last update timestamp
 */
public record StaffResponse(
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
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
