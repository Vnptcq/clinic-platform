package com.hustle.clinic.modules.lab.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.lab.enums.LabPriority;
import com.hustle.clinic.modules.lab.enums.LabTestStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * LabOrderItem - Individual lab test within a LabOrder
 * 
 * Each item represents one lab test (e.g., CBC, Blood Glucose, Urinalysis)
 * 
 * CRITICAL INTEGRATION:
 * - service_catalog_id → ServiceCatalog where service_type = LAB
 * - medical_service_id → MedicalService (with price snapshot from Phase 4.2)
 * 
 * WORKFLOW:
 * - When creating LabOrderItem, system automatically:
 *   1. Validates ServiceCatalog.service_type = LAB
 *   2. Creates MedicalService with price snapshot
 *   3. Links medical_service_id to the MedicalService
 * 
 * BUSINESS RULES:
 * - ServiceCatalog must be ACTIVE
 * - Cannot modify after LabOrder.status = VERIFIED
 * - Sample type must be specified (Blood, Urine, etc.)
 */
@Entity
@Table(name = "lab_order_items", indexes = {
    @Index(name = "idx_lab_order_items_order", columnList = "lab_order_id"),
    @Index(name = "idx_lab_order_items_service", columnList = "service_catalog_id"),
    @Index(name = "idx_lab_order_items_medical_service", columnList = "medical_service_id"),
    @Index(name = "idx_lab_order_items_status", columnList = "status")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class LabOrderItem extends AuditableEntity {

    @NotNull(message = "Lab order is required")
    @Column(name = "lab_order_id", nullable = false)
    private UUID labOrderId;

    @NotNull(message = "Service catalog is required")
    @Column(name = "service_catalog_id", nullable = false)
    private UUID serviceCatalogId;

    @NotNull(message = "Medical service is required")
    @Column(name = "medical_service_id", nullable = false)
    private UUID medicalServiceId;

    @NotNull(message = "Sample type is required")
    @Column(name = "sample_type", nullable = false, length = 50)
    private String sampleType;

    @NotNull(message = "Priority is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    @Builder.Default
    private LabPriority priority = LabPriority.NORMAL;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private LabTestStatus status = LabTestStatus.PENDING;

    /**
     * Check if test is completed
     */
    public boolean isCompleted() {
        return status == LabTestStatus.COMPLETED;
    }

    /**
     * Check if test can transition to next status
     */
    public boolean canTransitionTo(LabTestStatus newStatus) {
        return switch (status) {
            case PENDING -> newStatus == LabTestStatus.COLLECTED;
            case COLLECTED -> newStatus == LabTestStatus.PROCESSING;
            case PROCESSING -> newStatus == LabTestStatus.COMPLETED;
            case COMPLETED -> false;
        };
    }
}
