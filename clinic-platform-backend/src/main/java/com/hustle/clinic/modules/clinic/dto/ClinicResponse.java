package com.hustle.clinic.modules.clinic.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.common.enums.Status;

/**
 * Response DTO for clinic data
 * 
 * @param id Clinic UUID
 * @param name Clinic name
 * @param code Unique clinic code
 * @param address Physical address
 * @param phone Contact phone
 * @param email Contact email
 * @param status Clinic status
 * @param createdAt Creation timestamp
 * @param updatedAt Last update timestamp
 */
public record ClinicResponse(
    UUID id,
    String name,
    String code,
    String address,
    String phone,
    String email,
    Status status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
