package com.hustle.clinic.modules.billing.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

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
 * Invoice Entity - Phase 5.1 Billing Core
 * 
 * CRITICAL RULES:
 * 1. Strict workflow: DRAFT → ISSUED → PAID | CANCELLED
 * 2. ONE invoice per appointment (UNIQUE constraint)
 * 3. Snapshot all amounts (subtotal, tax, discount, insurance, total)
 * 4. ISSUED/PAID/CANCELLED invoices are IMMUTABLE
 * 5. Formula: total = subtotal + tax - discount - insurance
 * 
 * Relationships:
 * - 1 Appointment → 1 Invoice
 * - 1 Patient → N Invoices
 * - 1 Invoice → N InvoiceItems
 */
@Entity
@Table(name = "invoices")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Invoice extends BaseEntity {

    /**
     * Clinic ID - Multi-tenant scoping (REQUIRED)
     */
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    /**
     * Patient ID - Who receives this invoice
     */
    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    /**
     * Appointment ID - ONE invoice per appointment (UNIQUE)
     */
    @Column(name = "appointment_id", nullable = false, unique = true)
    private UUID appointmentId;

    /**
     * Invoice Number - Human-readable unique identifier
     * Format: INV-{year}{month}-{sequence}
     * Example: INV-202512-00001
     * Generated when status transitions to ISSUED
     */
    @Column(name = "invoice_number", unique = true, length = 50)
    private String invoiceNumber;

    /**
     * Invoice Status - Workflow state
     * DRAFT → ISSUED → PAID | CANCELLED
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InvoiceStatus status;

    /**
     * Subtotal Amount - Sum of all invoice items
     * subtotal = SUM(InvoiceItem.amount)
     * SNAPSHOT - does not auto-update
     */
    @Column(name = "subtotal_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotalAmount;

    /**
     * Tax Amount - Snapshot of tax calculation
     * Configurable via SystemSetting (Phase 5.3)
     * Default: 0
     */
    @Column(name = "tax_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal taxAmount;

    /**
     * Discount Amount - Manual discount (future enhancement)
     * Default: 0
     */
    @Column(name = "discount_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal discountAmount;

    /**
     * Insurance Covered Amount - Amount covered by insurance (Phase 5.2)
     * Default: 0 (no insurance in Phase 5.1)
     */
    @Column(name = "insurance_covered_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal insuranceCoveredAmount;

    /**
     * Total Amount - Final amount patient needs to pay
     * Formula: total = subtotal + tax - discount - insurance
     * SNAPSHOT - recalculated only when explicitly requested
     */
    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Insurance Amount - Phase 5.3 Insurance Core
     * Amount insurance will pay (from approved InsuranceClaim)
     * Set when claim is APPROVED
     * NULL = no insurance claim or not yet approved
     * IMMUTABLE after set
     */
    @Column(name = "insurance_amount", precision = 18, scale = 2)
    private BigDecimal insuranceAmount;

    /**
     * Patient Pay Amount - Phase 5.3 Insurance Core
     * Amount patient must pay after insurance
     * Formula: patient_pay_amount = total - insurance_amount
     * Set when claim is APPROVED
     * NULL = no insurance claim or not yet approved
     * IMMUTABLE after set
     */
    @Column(name = "patient_pay_amount", precision = 18, scale = 2)
    private BigDecimal patientPayAmount;

    /**
     * Issued At - When invoice was issued (ISSUED status)
     * NULL for DRAFT invoices
     */
    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    /**
     * Issued By - UUID of user who issued the invoice
     * Doctor or billing staff
     */
    @Column(name = "issued_by")
    private UUID issuedBy;

    /**
     * Cancelled Reason - Required when status = CANCELLED
     */
    @Column(name = "cancelled_reason", columnDefinition = "TEXT")
    private String cancelledReason;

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
        if (status == null) {
            status = InvoiceStatus.DRAFT;
        }
        // Initialize amounts to zero if null
        if (subtotalAmount == null) {
            subtotalAmount = BigDecimal.ZERO;
        }
        if (taxAmount == null) {
            taxAmount = BigDecimal.ZERO;
        }
        if (discountAmount == null) {
            discountAmount = BigDecimal.ZERO;
        }
        if (insuranceCoveredAmount == null) {
            insuranceCoveredAmount = BigDecimal.ZERO;
        }
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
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
     * Check if invoice can be modified (add/remove items)
     * Only DRAFT invoices are modifiable
     */
    public boolean isModifiable() {
        return status != null && status.isModifiable();
    }

    /**
     * Check if invoice is in final state (PAID or CANCELLED)
     */
    public boolean isFinal() {
        return status != null && status.isFinal();
    }

    /**
     * Check if invoice has been issued
     */
    public boolean isIssued() {
        return status == InvoiceStatus.ISSUED;
    }

    /**
     * Check if invoice has been paid
     */
    public boolean isPaid() {
        return status == InvoiceStatus.PAID;
    }

    /**
     * Check if invoice has been cancelled
     */
    public boolean isCancelled() {
        return status == InvoiceStatus.CANCELLED;
    }

    /**
     * Check if invoice is draft
     */
    public boolean isDraft() {
        return status == InvoiceStatus.DRAFT;
    }

    /**
     * Validate if status transition is allowed
     */
    public boolean canTransitionTo(InvoiceStatus newStatus) {
        return status != null && status.canTransitionTo(newStatus);
    }

    /**
     * Recalculate total amount based on formula
     * total = subtotal + tax - discount - insurance
     */
    public void recalculateTotal() {
        this.totalAmount = subtotalAmount
            .add(taxAmount)
            .subtract(discountAmount)
            .subtract(insuranceCoveredAmount);
    }

    /**
     * Check if invoice has insurance claim approved
     * Phase 5.3 Insurance Core
     */
    public boolean hasApprovedInsuranceClaim() {
        return insuranceAmount != null && insuranceAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if insurance amounts are balanced
     * Phase 5.3 Insurance Core
     * Formula: total = insurance + patient_pay
     */
    public boolean isInsuranceBalanced() {
        if (insuranceAmount == null || patientPayAmount == null) {
            return true; // No insurance claim yet
        }
        BigDecimal calculatedTotal = insuranceAmount.add(patientPayAmount);
        return calculatedTotal.compareTo(totalAmount) == 0;
    }
}
