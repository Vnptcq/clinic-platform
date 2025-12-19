package com.hustle.clinic.modules.billing.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hustle.clinic.modules.billing.entity.Invoice;
import com.hustle.clinic.modules.billing.enums.InvoiceStatus;

/**
 * Repository for Invoice entity
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    /**
     * Find invoice by ID and clinic ID (multi-tenant)
     */
    @Query("SELECT i FROM Invoice i WHERE i.id = :id AND i.clinicId = :clinicId AND i.deletedAt IS NULL")
    Optional<Invoice> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    /**
     * Find invoice by appointment ID and clinic ID
     * CRITICAL: ONE invoice per appointment
     */
    @Query("SELECT i FROM Invoice i WHERE i.appointmentId = :appointmentId AND i.clinicId = :clinicId AND i.deletedAt IS NULL")
    Optional<Invoice> findByAppointmentIdAndClinicId(@Param("appointmentId") UUID appointmentId, 
                                                     @Param("clinicId") UUID clinicId);

    /**
     * Check if invoice exists for appointment
     * Used to enforce ONE invoice per appointment rule
     */
    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM Invoice i " +
           "WHERE i.appointmentId = :appointmentId AND i.clinicId = :clinicId AND i.deletedAt IS NULL")
    boolean existsByAppointmentIdAndClinicId(@Param("appointmentId") UUID appointmentId,
                                            @Param("clinicId") UUID clinicId);

    /**
     * Find all invoices for a patient
     */
    @Query("SELECT i FROM Invoice i WHERE i.patientId = :patientId AND i.clinicId = :clinicId " +
           "AND i.deletedAt IS NULL ORDER BY i.createdAt DESC")
    List<Invoice> findAllByPatientIdAndClinicId(@Param("patientId") UUID patientId,
                                                @Param("clinicId") UUID clinicId);

    /**
     * Find all invoices by status
     */
    @Query("SELECT i FROM Invoice i WHERE i.clinicId = :clinicId AND i.status = :status " +
           "AND i.deletedAt IS NULL ORDER BY i.createdAt DESC")
    List<Invoice> findAllByClinicIdAndStatus(@Param("clinicId") UUID clinicId,
                                            @Param("status") InvoiceStatus status);

    /**
     * Find all invoices for clinic
     */
    @Query("SELECT i FROM Invoice i WHERE i.clinicId = :clinicId AND i.deletedAt IS NULL " +
           "ORDER BY i.createdAt DESC")
    List<Invoice> findAllByClinicId(@Param("clinicId") UUID clinicId);

    /**
     * Find invoices issued within date range
     */
    @Query("SELECT i FROM Invoice i WHERE i.clinicId = :clinicId " +
           "AND i.issuedAt BETWEEN :startDate AND :endDate " +
           "AND i.deletedAt IS NULL ORDER BY i.issuedAt DESC")
    List<Invoice> findIssuedInvoicesByDateRange(@Param("clinicId") UUID clinicId,
                                                @Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate);

    /**
     * Find invoice by invoice number
     * Invoice number is unique
     */
    @Query("SELECT i FROM Invoice i WHERE i.invoiceNumber = :invoiceNumber " +
           "AND i.clinicId = :clinicId AND i.deletedAt IS NULL")
    Optional<Invoice> findByInvoiceNumberAndClinicId(@Param("invoiceNumber") String invoiceNumber,
                                                     @Param("clinicId") UUID clinicId);

    /**
     * Check if invoice number exists
     * Used for generating unique invoice numbers
     */
    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM Invoice i " +
           "WHERE i.invoiceNumber = :invoiceNumber AND i.deletedAt IS NULL")
    boolean existsByInvoiceNumber(@Param("invoiceNumber") String invoiceNumber);

    /**
     * Get next invoice sequence number for year-month
     * Used for generating invoice numbers
     */
    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(i.invoiceNumber, 13, 5) AS int)), 0) " +
           "FROM Invoice i WHERE i.invoiceNumber LIKE :prefix% AND i.deletedAt IS NULL")
    Integer getMaxSequenceForPrefix(@Param("prefix") String prefix);

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all invoices by patient and clinic (alias for existing method)
     */
    @Query("SELECT i FROM Invoice i WHERE i.patientId = :patientId AND i.clinicId = :clinicId AND i.deletedAt IS NULL ORDER BY i.issuedAt DESC")
    List<Invoice> findByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);
}
