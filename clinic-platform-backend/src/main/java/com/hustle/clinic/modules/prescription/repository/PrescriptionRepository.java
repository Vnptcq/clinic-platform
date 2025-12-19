package com.hustle.clinic.modules.prescription.repository;

import com.hustle.clinic.modules.prescription.entity.Prescription;
import com.hustle.clinic.modules.prescription.enums.PrescriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Prescription entity
 */
@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    /**
     * Find prescription by ID and clinic ID (multi-tenant scoping)
     */
    @Query("SELECT p FROM Prescription p WHERE p.id = :id AND p.clinicId = :clinicId AND p.deletedAt IS NULL")
    Optional<Prescription> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    /**
     * Find prescription by medical record ID and clinic ID
     * ONE prescription per medical record
     */
    @Query("SELECT p FROM Prescription p WHERE p.medicalRecordId = :medicalRecordId AND p.clinicId = :clinicId AND p.deletedAt IS NULL")
    Optional<Prescription> findByMedicalRecordIdAndClinicId(
        @Param("medicalRecordId") UUID medicalRecordId,
        @Param("clinicId") UUID clinicId);

    /**
     * Find all prescriptions for clinic by status
     */
    @Query("SELECT p FROM Prescription p WHERE p.clinicId = :clinicId AND p.status = :status AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    List<Prescription> findAllByClinicIdAndStatus(
        @Param("clinicId") UUID clinicId,
        @Param("status") PrescriptionStatus status);

    /**
     * Find all prescriptions prescribed by a doctor
     */
    @Query("SELECT p FROM Prescription p WHERE p.clinicId = :clinicId AND p.prescribedBy = :prescribedBy AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    List<Prescription> findAllByClinicIdAndPrescribedBy(
        @Param("clinicId") UUID clinicId,
        @Param("prescribedBy") UUID prescribedBy);

    /**
     * Check if prescription exists for medical record
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Prescription p WHERE p.medicalRecordId = :medicalRecordId AND p.clinicId = :clinicId AND p.deletedAt IS NULL")
    boolean existsByMedicalRecordIdAndClinicId(
        @Param("medicalRecordId") UUID medicalRecordId,
        @Param("clinicId") UUID clinicId);

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all prescriptions by patient and clinic
     */
    @Query("SELECT p FROM Prescription p WHERE p.patientId = :patientId AND p.clinicId = :clinicId AND p.deletedAt IS NULL ORDER BY p.issuedAt DESC")
    List<Prescription> findByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);

    /**
     * Find prescriptions by patient, clinic and status list
     */
    @Query("SELECT p FROM Prescription p WHERE p.patientId = :patientId AND p.clinicId = :clinicId AND p.status IN :statuses AND p.deletedAt IS NULL ORDER BY p.issuedAt DESC")
    List<Prescription> findByPatientIdAndClinicIdAndStatusIn(
        @Param("patientId") UUID patientId,
        @Param("clinicId") UUID clinicId,
        @Param("statuses") List<String> statuses);

    /**
     * Count active prescriptions
     */
    @Query("SELECT COUNT(p) FROM Prescription p WHERE p.patientId = :patientId AND p.clinicId = :clinicId AND p.status IN :statuses AND p.deletedAt IS NULL")
    long countByPatientIdAndClinicIdAndStatusIn(
        @Param("patientId") UUID patientId,
        @Param("clinicId") UUID clinicId,
        @Param("statuses") List<String> statuses);
}
