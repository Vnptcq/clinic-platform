package com.hustle.clinic.modules.appointment.dto;

import com.hustle.clinic.modules.appointment.enums.QueueStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for queue response
 */
public record QueueResponse(
    UUID id,
    UUID clinicId,
    UUID appointmentId,
    LocalDate queueDate,
    Integer queueNumber,
    String formattedQueueNumber,
    QueueStatus status,
    LocalDateTime calledAt,
    LocalDateTime servingStartedAt,
    LocalDateTime completedAt,
    LocalDateTime skippedAt,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
