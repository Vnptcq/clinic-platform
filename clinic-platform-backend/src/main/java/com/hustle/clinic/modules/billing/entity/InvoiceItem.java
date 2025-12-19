package com.hustle.clinic.modules.billing.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.billing.enums.InvoiceItemSourceType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Invoice Item Entity - Phase 5.1 Billing Core
 * 
 * CRITICAL RULES:
 * 1. Each item links to a source (MedicalService or PrescriptionItem)
 * 2. Snapshot unit_price at invoice creation time
 * 3. amount = quantity * unit_price
 * 4. Cannot modify items when invoice status ≠ DRAFT
 * 5. Description is human-readable snapshot
 * 
 * Source Types:
 * - MEDICAL_SERVICE: From Phase 4.2 (consultations, procedures, lab tests, imaging)
 * - PRESCRIPTION: From Phase 4.4 (medications)
 */
@Entity
@Table(name = "invoice_items")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceItem extends BaseEntity {

    /**
     * Invoice ID - Parent invoice
     */
    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;

    /**
     * Source Type - Where this item comes from
     * MEDICAL_SERVICE or PRESCRIPTION
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 30)
    private InvoiceItemSourceType sourceType;

    /**
     * Source ID - UUID of the source entity
     * - If source_type = MEDICAL_SERVICE → medical_services.id
     * - If source_type = PRESCRIPTION → prescription_items.id
     */
    @Column(name = "source_id", nullable = false)
    private UUID sourceId;

    /**
     * Description - Human-readable snapshot of the item
     * Examples:
     * - "General Consultation - Dr. John Doe"
     * - "Complete Blood Count (CBC) - Lab Test"
     * - "Paracetamol 500mg - 20 tablets"
     * 
     * SNAPSHOT - does not update if source changes
     */
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    /**
     * Quantity - Number of units
     * - For services: typically 1
     * - For medications: number of units (tablets, boxes, etc.)
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * Unit Price - Price per unit (SNAPSHOT)
     * Copied from:
     * - MedicalService.total_price (for MEDICAL_SERVICE)
     * - MedicalService.total_price via PrescriptionItem (for PRESCRIPTION)
     * 
     * CRITICAL: This is a SNAPSHOT - does not update if source price changes
     */
    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;

    /**
     * Amount - Total amount for this line item
     * Formula: amount = quantity * unit_price
     */
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    /**
     * Created At - Audit field
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Updated At - Audit field
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Pre-persist hook
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        // Calculate amount if not set
        if (amount == null && quantity != null && unitPrice != null) {
            calculateAmount();
        }
    }

    /**
     * Pre-update hook
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Calculate amount based on quantity and unit price
     * amount = quantity * unit_price
     */
    public void calculateAmount() {
        if (quantity != null && unitPrice != null) {
            this.amount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    /**
     * Check if item is from medical service
     */
    public boolean isMedicalService() {
        return sourceType == InvoiceItemSourceType.MEDICAL_SERVICE;
    }

    /**
     * Check if item is from prescription
     */
    public boolean isPrescription() {
        return sourceType == InvoiceItemSourceType.PRESCRIPTION;
    }
}
