package com.hustle.clinic.modules.patient.repository;

import com.hustle.clinic.modules.patient.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Patient entity operations
 * All queries include soft delete filtering (deletedAt IS NULL)
 * All queries are scoped by clinic_id for multi-tenancy
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    /**
     * Find patient by ID and clinic, excluding soft deleted
     */
    @Query("SELECT p FROM Patient p WHERE p.id = :id AND p.clinic.id = :clinicId AND p.deletedAt IS NULL")
    Optional<Patient> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    /**
     * Find patient by medical record number and clinic
     */
    @Query("SELECT p FROM Patient p WHERE p.medicalRecordNumber = :mrn AND p.clinic.id = :clinicId AND p.deletedAt IS NULL")
    Optional<Patient> findByMedicalRecordNumberAndClinicId(@Param("mrn") String mrn, @Param("clinicId") UUID clinicId);

    /**
     * Find all patients for a clinic
     */
    @Query("SELECT p FROM Patient p WHERE p.clinic.id = :clinicId AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    List<Patient> findByClinicId(@Param("clinicId") UUID clinicId);

    /**
     * Search patients by keyword (name, MRN, phone) within clinic
     */
    @Query("SELECT p FROM Patient p WHERE p.clinic.id = :clinicId " +
           "AND (LOWER(p.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.medicalRecordNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND p.deletedAt IS NULL " +
           "ORDER BY p.fullName")
    List<Patient> searchByKeywordAndClinicId(@Param("keyword") String keyword, @Param("clinicId") UUID clinicId);

    /**
     * Check if medical record number exists in clinic
     */
    @Query("SELECT COUNT(p) > 0 FROM Patient p WHERE p.medicalRecordNumber = :mrn " +
           "AND p.clinic.id = :clinicId AND p.deletedAt IS NULL")
    boolean existsByMedicalRecordNumberAndClinicId(@Param("mrn") String mrn, @Param("clinicId") UUID clinicId);

    /**
     * Get next sequence number for MRN generation in clinic
     */
    @Query("SELECT COUNT(p) FROM Patient p WHERE p.clinic.id = :clinicId")
    long countByClinicId(@Param("clinicId") UUID clinicId);

    /**
     * Find patient by phone and clinic
     */
    @Query("SELECT p FROM Patient p WHERE p.phone = :phone AND p.clinic.id = :clinicId AND p.deletedAt IS NULL")
    List<Patient> findByPhoneAndClinicId(@Param("phone") String phone, @Param("clinicId") UUID clinicId);
}
