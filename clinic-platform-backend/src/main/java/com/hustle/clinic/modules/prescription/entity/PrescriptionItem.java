package com.hustle.clinic.modules.prescription.entity;

import com.hustle.clinic.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PrescriptionItem entity - Individual medication in prescription
 * 
 * CRITICAL RULES:
 * - ServiceCatalog.service_type MUST = MEDICATION (via ServiceCategory)
 * - Each item creates MedicalService with price snapshot (Phase 4.2 integration)
 * - medical_service_id links to price snapshot (NEVER store price directly)
 * - Controlled medications (is_controlled = true) require Doctor role
 * - quantity > 0, duration_days > 0
 * - dosage and frequency NOT NULL
 * 
 * DISPENSING:
 * - is_dispensed tracks if medication was given to patient
 * - dispensed_at records when medication was dispensed
 */
@Entity
@Table(name = "prescription_items", indexes = {
    @Index(name = "idx_prescription_items_prescription", columnList = "prescription_id"),
    @Index(name = "idx_prescription_items_service", columnList = "service_catalog_id"),
    @Index(name = "idx_prescription_items_medical_service", columnList = "medical_service_id"),
    @Index(name = "idx_prescription_items_dispensed", columnList = "is_dispensed")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionItem extends BaseEntity {

    @NotNull(message = "Prescription is required")
    @Column(name = "prescription_id", nullable = false)
    private UUID prescriptionId;

    @NotNull(message = "Service catalog is required")
    @Column(name = "service_catalog_id", nullable = false)
    private UUID serviceCatalogId; // MUST be service_type = MEDICATION

    @NotNull(message = "Medical service is required")
    @Column(name = "medical_service_id", nullable = false)
    private UUID medicalServiceId; // Link to price snapshot from Phase 4.2

    // Medication instructions
    @NotBlank(message = "Dosage is required")
    @Column(name = "dosage", nullable = false, length = 100)
    private String dosage; // e.g., "500mg", "10ml"

    @NotBlank(message = "Frequency is required")
    @Column(name = "frequency", nullable = false, length = 100)
    private String frequency; // e.g., "2 times/day", "Every 6 hours"

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // Additional instructions

    // Dispensing tracking
    @Column(name = "is_dispensed", nullable = false)
    private Boolean isDispensed = false;

    @Column(name = "dispensed_at")
    private LocalDateTime dispensedAt;

    /**
     * Check if item is dispensed
     */
    public boolean isDispensed() {
        return Boolean.TRUE.equals(isDispensed);
    }

    /**
     * Mark item as dispensed
     */
    public void markDispensed() {
        this.isDispensed = true;
        this.dispensedAt = LocalDateTime.now();
    }
}
