package com.hustle.clinic.modules.medical.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for adding an attachment to a medical record
 */
public record AddMedicalAttachmentRequest(
    @NotBlank(message = "File type is required")
    @Pattern(regexp = "IMAGE|PDF|DICOM", message = "File type must be IMAGE, PDF, or DICOM")
    String fileType,

    @NotBlank(message = "File URL is required")
    String fileUrl,

    String fileName,
    Long fileSize,
    String description
) {
}
