package com.hustle.clinic.modules.prescription.entity;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.prescription.enums.PrescriptionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Prescription entity - Medication prescription for medical record
 * 
 * CRITICAL RULES:
 * - ONE prescription per medical_record_id (UNIQUE constraint)
 * - Can only be created when MedicalRecord.is_finalized = false
 * - DRAFT: Content modifiable
 * - ISSUED: Content IMMUTABLE, ready for dispensing
 * - DISPENSED: FINAL state, no modifications
 * - CANCELLED: Can cancel before DISPENSED, reason REQUIRED
 * 
 * WORKFLOW: DRAFT → ISSUED → DISPENSED
 *                  ↓
 *              CANCELLED
 */
@Entity
@Table(name = "prescriptions", indexes = {
    @Index(name = "idx_prescriptions_clinic", columnList = "clinic_id"),
    @Index(name = "idx_prescriptions_medical_record", columnList = "medical_record_id"),
    @Index(name = "idx_prescriptions_status", columnList = "status"),
    @Index(name = "idx_prescriptions_prescribed_by", columnList = "prescribed_by")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_prescription_medical_record", columnNames = "medical_record_id")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Prescription extends BaseEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Medical record is required")
    @Column(name = "medical_record_id", nullable = false, unique = true)
    private UUID medicalRecordId;

    @NotNull(message = "Prescriber is required")
    @Column(name = "prescribed_by", nullable = false)
    private UUID prescribedBy; // Doctor UUID

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PrescriptionStatus status;

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancelled_reason", columnDefinition = "TEXT")
    private String cancelledReason;

    /**
     * Check if prescription is modifiable
     * Only DRAFT prescriptions can be modified
     */
    public boolean isModifiable() {
        return status != null && status.isModifiable();
    }

    /**
     * Check if prescription is issued and ready for dispensing
     */
    public boolean isIssued() {
        return status != null && status.isIssued();
    }

    /**
     * Check if prescription is in final state
     */
    public boolean isFinal() {
        return status != null && status.isFinal();
    }

    /**
     * Check if prescription is dispensed
     */
    public boolean isDispensed() {
        return PrescriptionStatus.DISPENSED.equals(status);
    }

    /**
     * Check if prescription is cancelled
     */
    public boolean isCancelled() {
        return PrescriptionStatus.CANCELLED.equals(status);
    }

    /**
     * Validate state transition
     * 
     * @param newStatus target status
     * @return true if transition is allowed
     */
    public boolean canTransitionTo(PrescriptionStatus newStatus) {
        if (status == null || newStatus == null) {
            return false;
        }
        return status.canTransitionTo(newStatus);
    }
}
