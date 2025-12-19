package com.hustle.clinic.modules.medical.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for medical attachment response
 */
public record MedicalAttachmentResponse(
    UUID id,
    UUID medicalRecordId,
    String fileType,
    String fileUrl,
    String fileName,
    Long fileSize,
    String description,
    LocalDateTime createdAt
) {
}
