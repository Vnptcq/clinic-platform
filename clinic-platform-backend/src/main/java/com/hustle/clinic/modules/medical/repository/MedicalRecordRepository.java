package com.hustle.clinic.modules.medical.repository;

import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for MedicalRecord entity
 */
@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {

    /**
     * Find medical record by ID and clinic ID (tenant scoping)
     */
    @Query("SELECT m FROM MedicalRecord m WHERE m.id = :id AND m.clinicId = :clinicId AND m.deletedAt IS NULL")
    Optional<MedicalRecord> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    /**
     * Find medical record by appointment ID and clinic ID
     */
    @Query("SELECT m FROM MedicalRecord m WHERE m.appointmentId = :appointmentId AND m.clinicId = :clinicId AND m.deletedAt IS NULL")
    Optional<MedicalRecord> findByAppointmentIdAndClinicId(@Param("appointmentId") UUID appointmentId, @Param("clinicId") UUID clinicId);

    /**
     * Find all medical records for a patient
     */
    @Query("SELECT m FROM MedicalRecord m WHERE m.patientId = :patientId AND m.clinicId = :clinicId AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<MedicalRecord> findAllByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);

    /**
     * Find all medical records by doctor
     */
    @Query("SELECT m FROM MedicalRecord m WHERE m.doctorId = :doctorId AND m.clinicId = :clinicId AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<MedicalRecord> findAllByDoctorIdAndClinicId(@Param("doctorId") UUID doctorId, @Param("clinicId") UUID clinicId);

    /**
     * Find all finalized medical records for a patient
     */
    @Query("SELECT m FROM MedicalRecord m WHERE m.patientId = :patientId AND m.clinicId = :clinicId AND m.isFinalized = true AND m.deletedAt IS NULL ORDER BY m.finalizedAt DESC")
    List<MedicalRecord> findAllFinalizedByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);

    /**
     * Check if medical record exists for appointment
     */
    @Query("SELECT COUNT(m) > 0 FROM MedicalRecord m WHERE m.appointmentId = :appointmentId AND m.clinicId = :clinicId AND m.deletedAt IS NULL")
    boolean existsByAppointmentIdAndClinicId(@Param("appointmentId") UUID appointmentId, @Param("clinicId") UUID clinicId);

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all medical records by patient and clinic (alias for existing method)
     */
    @Query("SELECT m FROM MedicalRecord m WHERE m.patientId = :patientId AND m.clinicId = :clinicId AND m.deletedAt IS NULL ORDER BY m.createdAt DESC")
    List<MedicalRecord> findByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);
}
