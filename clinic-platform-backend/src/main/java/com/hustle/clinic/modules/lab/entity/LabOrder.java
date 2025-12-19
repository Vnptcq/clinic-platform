package com.hustle.clinic.modules.lab.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.lab.enums.LabOrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * LabOrder - Order level entity for laboratory tests
 * 
 * Represents one lab order session within a MedicalRecord
 * 
 * WORKFLOW: CREATED → COLLECTED → PROCESSING → COMPLETED → VERIFIED
 * 
 * CRITICAL RULES:
 * - Cannot be created if MedicalRecord.is_finalized = true
 * - Cannot be modified after status = VERIFIED
 * - VERIFIED state is FINAL and IMMUTABLE
 * - ordered_by must be Doctor role
 * - verified_by must be Doctor role
 * 
 * Phase 4.3 integration:
 * - Links to MedicalRecord (Phase 4.1)
 * - Each LabOrderItem links to ServiceCatalog (Phase 4.2) with LAB type
 * - Price snapshot via MedicalService (Phase 4.2)
 */
@Entity
@Table(name = "lab_orders", indexes = {
    @Index(name = "idx_lab_orders_clinic", columnList = "clinic_id"),
    @Index(name = "idx_lab_orders_medical_record", columnList = "medical_record_id"),
    @Index(name = "idx_lab_orders_status", columnList = "status"),
    @Index(name = "idx_lab_orders_ordered_by", columnList = "ordered_by")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class LabOrder extends AuditableEntity {

    @NotNull(message = "Clinic ID is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Medical record is required")
    @Column(name = "medical_record_id", nullable = false)
    private UUID medicalRecordId;

    @NotNull(message = "Ordered by (Doctor) is required")
    @Column(name = "ordered_by", nullable = false)
    private UUID orderedBy;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private LabOrderStatus status = LabOrderStatus.CREATED;

    @NotNull(message = "Ordered at is required")
    @Column(name = "ordered_at", nullable = false)
    private LocalDateTime orderedAt;

    @Column(name = "verified_by")
    private UUID verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Check if order is verified (final, immutable)
     */
    public boolean isVerified() {
        return status == LabOrderStatus.VERIFIED;
    }

    /**
     * Check if order can be modified
     */
    public boolean isModifiable() {
        return !isVerified();
    }

    /**
     * Check if order can transition to next status
     */
    public boolean canTransitionTo(LabOrderStatus newStatus) {
        if (isVerified()) {
            return false;
        }

        return switch (status) {
            case CREATED -> newStatus == LabOrderStatus.COLLECTED;
            case COLLECTED -> newStatus == LabOrderStatus.PROCESSING;
            case PROCESSING -> newStatus == LabOrderStatus.COMPLETED;
            case COMPLETED -> newStatus == LabOrderStatus.VERIFIED;
            case VERIFIED -> false;
        };
    }
}
