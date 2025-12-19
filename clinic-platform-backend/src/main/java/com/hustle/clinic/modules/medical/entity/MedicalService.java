package com.hustle.clinic.modules.medical.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * MedicalService entity - Links services performed to medical records
 * 
 * PHASE 4.2 EXTENDED - Now with price snapshot functionality
 * 
 * Represents services like:
 * - Examinations (khám)
 * - Lab tests (xét nghiệm)
 * - Diagnostic imaging (chẩn đoán hình ảnh)
 * 
 * CRITICAL RULES:
 * - Can only be added to non-finalized medical records
 * - Cannot be modified after record finalization
 * - Price is SNAPSHOT at time of service addition (immutable)
 * - service_catalog_id references ServiceCatalog for traceability
 * - performer_id references Staff who performed the service
 * 
 * PRICE CALCULATION:
 * - unit_price: Price per unit (snapshot from ServicePrice)
 * - quantity: Number of units
 * - total_price: unit_price * quantity (calculated, immutable)
 */
@Entity
@Table(name = "medical_services", indexes = {
    @Index(name = "idx_medical_services_record_id", columnList = "medical_record_id"),
    @Index(name = "idx_medical_services_service_id", columnList = "service_id"),
    @Index(name = "idx_medical_services_performer_id", columnList = "performer_id"),
    @Index(name = "idx_medical_services_catalog_id", columnList = "service_catalog_id")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalService extends AuditableEntity {

    @NotNull(message = "Medical record is required")
    @Column(name = "medical_record_id", nullable = false)
    private UUID medicalRecordId;

    @NotNull(message = "Service is required")
    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    /**
     * Phase 4.2: Reference to ServiceCatalog for traceability
     * Allows tracking service details even if catalog is updated later
     */
    @Column(name = "service_catalog_id")
    private UUID serviceCatalogId;

    @Column(name = "performer_id")
    private UUID performerId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(name = "quantity", nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    /**
     * @deprecated Use unit_price instead (Phase 4.2)
     * Kept for backward compatibility with Phase 4.1
     */
    @Deprecated
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * Phase 4.2: Unit price snapshot at time of service addition
     * IMMUTABLE - never updated after creation
     */
    @NotNull(message = "Unit price is required")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Phase 4.2: Total price = unit_price * quantity
     * IMMUTABLE - calculated once at creation
     */
    @NotNull(message = "Total price is required")
    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Calculate total price from unit price and quantity
     */
    public void calculateTotalPrice() {
        if (unitPrice != null && quantity != null) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }
}
