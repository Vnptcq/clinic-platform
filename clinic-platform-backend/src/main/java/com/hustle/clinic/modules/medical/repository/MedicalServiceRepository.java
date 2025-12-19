package com.hustle.clinic.modules.medical.repository;

import com.hustle.clinic.modules.medical.entity.MedicalService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for MedicalService entity
 */
@Repository
public interface MedicalServiceRepository extends JpaRepository<MedicalService, UUID> {

    /**
     * Find all services for a medical record
     */
    @Query("SELECT ms FROM MedicalService ms WHERE ms.medicalRecordId = :medicalRecordId AND ms.deletedAt IS NULL ORDER BY ms.createdAt ASC")
    List<MedicalService> findAllByMedicalRecordId(@Param("medicalRecordId") UUID medicalRecordId);

    /**
     * Find all services performed by a staff member
     */
    @Query("SELECT ms FROM MedicalService ms WHERE ms.performerId = :performerId AND ms.deletedAt IS NULL ORDER BY ms.createdAt DESC")
    List<MedicalService> findAllByPerformerId(@Param("performerId") UUID performerId);
}
