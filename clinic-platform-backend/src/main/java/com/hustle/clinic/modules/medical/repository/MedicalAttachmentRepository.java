package com.hustle.clinic.modules.medical.repository;

import com.hustle.clinic.modules.medical.entity.MedicalAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for MedicalAttachment entity
 */
@Repository
public interface MedicalAttachmentRepository extends JpaRepository<MedicalAttachment, UUID> {

    /**
     * Find all attachments for a medical record
     */
    @Query("SELECT ma FROM MedicalAttachment ma WHERE ma.medicalRecordId = :medicalRecordId AND ma.deletedAt IS NULL ORDER BY ma.createdAt ASC")
    List<MedicalAttachment> findAllByMedicalRecordId(@Param("medicalRecordId") UUID medicalRecordId);
}
