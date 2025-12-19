package com.hustle.clinic.modules.patient.repository;

import com.hustle.clinic.modules.patient.entity.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Insurance entity operations
 * All queries include soft delete filtering for associated patients
 */
@Repository
public interface InsuranceRepository extends JpaRepository<Insurance, UUID> {

    /**
     * Find insurance by ID, excluding soft deleted
     */
    @Query("SELECT i FROM Insurance i WHERE i.id = :id AND i.deletedAt IS NULL")
    Optional<Insurance> findByIdAndNotDeleted(@Param("id") UUID id);

    /**
     * Find all insurances for a patient
     */
    @Query("SELECT i FROM Insurance i " +
           "WHERE i.patient.id = :patientId " +
           "AND i.deletedAt IS NULL " +
           "ORDER BY i.isPrimary DESC, i.expiryDate DESC")
    List<Insurance> findByPatientId(@Param("patientId") UUID patientId);

    /**
     * Find primary insurance for a patient
     */
    @Query("SELECT i FROM Insurance i " +
           "WHERE i.patient.id = :patientId " +
           "AND i.isPrimary = true " +
           "AND i.deletedAt IS NULL")
    Optional<Insurance> findPrimaryByPatientId(@Param("patientId") UUID patientId);

    /**
     * Find valid (non-expired) insurances for a patient
     */
    @Query("SELECT i FROM Insurance i " +
           "WHERE i.patient.id = :patientId " +
           "AND i.deletedAt IS NULL " +
           "AND (i.expiryDate IS NULL OR i.expiryDate >= CURRENT_DATE) " +
           "ORDER BY i.isPrimary DESC")
    List<Insurance> findValidByPatientId(@Param("patientId") UUID patientId);

    /**
     * Check if policy number exists for a patient
     */
    @Query("SELECT COUNT(i) > 0 FROM Insurance i " +
           "WHERE i.patient.id = :patientId " +
           "AND i.policyNumber = :policyNumber " +
           "AND i.deletedAt IS NULL")
    boolean existsByPatientIdAndPolicyNumber(@Param("patientId") UUID patientId, @Param("policyNumber") String policyNumber);
}
