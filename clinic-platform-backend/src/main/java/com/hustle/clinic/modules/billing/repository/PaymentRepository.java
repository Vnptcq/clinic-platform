package com.hustle.clinic.modules.billing.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hustle.clinic.modules.billing.entity.Payment;
import com.hustle.clinic.modules.billing.enums.PaymentStatus;

/**
 * Repository for Payment entity
 * 
 * CRITICAL queries:
 * - sumCompletedPaymentsByInvoiceId() - Calculate total paid (COMPLETED only)
 * - findAllByInvoiceId() - Get payment history for invoice
 * - getMaxSequenceForDate() - Generate payment reference
 */
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /**
     * Find payment by ID and clinic (security check)
     */
    Optional<Payment> findByIdAndClinicId(UUID id, UUID clinicId);

    /**
     * Find all payments for an invoice (any status)
     * Used for payment history and audit trail
     */
    List<Payment> findAllByInvoiceIdOrderByCreatedAtDesc(UUID invoiceId);

    /**
     * CRITICAL: Calculate total paid amount for invoice
     * Only COMPLETED payments affect invoice balance
     * 
     * Business rule: totalPaid = SUM(amount) WHERE status = COMPLETED
     */
    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.invoiceId = :invoiceId
        AND p.status = 'COMPLETED'
        """)
    BigDecimal sumCompletedPaymentsByInvoiceId(@Param("invoiceId") UUID invoiceId);

    /**
     * Check if payment reference already exists (for idempotency)
     */
    boolean existsByPaymentReference(String paymentReference);

    /**
     * Find payment by reference (for lookup by external systems)
     */
    Optional<Payment> findByPaymentReference(String paymentReference);

    /**
     * Find all payments for clinic by status
     * Used for filtering pending/completed/failed payments
     */
    List<Payment> findAllByClinicIdAndStatusOrderByCreatedAtDesc(UUID clinicId, PaymentStatus status);

    /**
     * CRITICAL: Get max sequence number for payment reference generation
     * Format: PAY-YYYYMMDD-NNNNN
     * 
     * Example: If PAY-20240115-00003 exists, returns 3
     */
    @Query("""
        SELECT COALESCE(MAX(
            CAST(
                SUBSTRING(p.paymentReference, LENGTH(p.paymentReference) - 4, 5)
                AS integer
            )
        ), 0)
        FROM Payment p
        WHERE p.paymentReference LIKE CONCAT('PAY-', :datePrefix, '-%')
        """)
    int getMaxSequenceForDate(@Param("datePrefix") String datePrefix);

    /**
     * Find all payments for invoice with specific status
     */
    List<Payment> findAllByInvoiceIdAndStatus(UUID invoiceId, PaymentStatus status);

    /**
     * Check if invoice has any COMPLETED payments
     * Used to verify if invoice can be cancelled
     */
    boolean existsByInvoiceIdAndStatus(UUID invoiceId, PaymentStatus status);

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all payments by patient and clinic
     */
    @Query("SELECT p FROM Payment p WHERE p.patientId = :patientId AND p.clinicId = :clinicId ORDER BY p.paymentDate DESC")
    List<Payment> findByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);
}
