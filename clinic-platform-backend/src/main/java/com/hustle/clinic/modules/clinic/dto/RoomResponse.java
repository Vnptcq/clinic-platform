package com.hustle.clinic.modules.clinic.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for room data
 * 
 * @param id Room UUID
 * @param name Room name
 * @param roomNumber Room number
 * @param departmentId Parent department UUID
 * @param departmentName Parent department name
 * @param clinicId Clinic UUID
 * @param clinicName Clinic name
 * @param description Room description
 * @param capacity Room capacity
 * @param createdAt Creation timestamp
 * @param updatedAt Last update timestamp
 */
public record RoomResponse(
    UUID id,
    String name,
    String roomNumber,
    UUID departmentId,
    String departmentName,
    UUID clinicId,
    String clinicName,
    String description,
    Integer capacity,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
