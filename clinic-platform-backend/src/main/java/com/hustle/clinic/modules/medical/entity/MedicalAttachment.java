package com.hustle.clinic.modules.medical.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * MedicalAttachment entity - Stores file attachments for medical records
 * 
 * Supported file types:
 * - IMAGE: X-rays, photos, scans
 * - PDF: Reports, documents
 * - DICOM: Medical imaging standard format
 * 
 * Business Rules:
 * - Can only be added to non-finalized medical records
 * - Cannot be deleted after record finalization
 * - File URL must be accessible and secured
 * - file_type must be validated
 */
@Entity
@Table(name = "medical_attachments", indexes = {
    @Index(name = "idx_medical_attachments_record_id", columnList = "medical_record_id"),
    @Index(name = "idx_medical_attachments_file_type", columnList = "file_type")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalAttachment extends AuditableEntity {

    @NotNull(message = "Medical record is required")
    @Column(name = "medical_record_id", nullable = false)
    private UUID medicalRecordId;

    @NotBlank(message = "File type is required")
    @Column(name = "file_type", nullable = false, length = 20)
    private String fileType;

    @NotBlank(message = "File URL is required")
    @Column(name = "file_url", nullable = false, length = 1000)
    private String fileUrl;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Check if file type is valid
     * 
     * @return true if file type is IMAGE, PDF, or DICOM
     */
    public boolean hasValidFileType() {
        return fileType != null && 
               (fileType.equalsIgnoreCase("IMAGE") || 
                fileType.equalsIgnoreCase("PDF") || 
                fileType.equalsIgnoreCase("DICOM"));
    }
}
