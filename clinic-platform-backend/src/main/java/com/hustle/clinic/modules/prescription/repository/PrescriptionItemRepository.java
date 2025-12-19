package com.hustle.clinic.modules.prescription.repository;

import com.hustle.clinic.modules.prescription.entity.PrescriptionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for PrescriptionItem entity
 */
@Repository
public interface PrescriptionItemRepository extends JpaRepository<PrescriptionItem, UUID> {

    /**
     * Find all items for a prescription
     */
    @Query("SELECT pi FROM PrescriptionItem pi WHERE pi.prescriptionId = :prescriptionId AND pi.deletedAt IS NULL ORDER BY pi.createdAt ASC")
    List<PrescriptionItem> findAllByPrescriptionId(@Param("prescriptionId") UUID prescriptionId);

    /**
     * Find all dispensed items for a prescription
     */
    @Query("SELECT pi FROM PrescriptionItem pi WHERE pi.prescriptionId = :prescriptionId AND pi.isDispensed = true AND pi.deletedAt IS NULL")
    List<PrescriptionItem> findAllDispensedByPrescriptionId(@Param("prescriptionId") UUID prescriptionId);

    /**
     * Count total items in a prescription
     */
    @Query("SELECT COUNT(pi) FROM PrescriptionItem pi WHERE pi.prescriptionId = :prescriptionId AND pi.deletedAt IS NULL")
    long countByPrescriptionId(@Param("prescriptionId") UUID prescriptionId);

    /**
     * Count dispensed items in a prescription
     */
    @Query("SELECT COUNT(pi) FROM PrescriptionItem pi WHERE pi.prescriptionId = :prescriptionId AND pi.isDispensed = true AND pi.deletedAt IS NULL")
    long countDispensedByPrescriptionId(@Param("prescriptionId") UUID prescriptionId);

    /**
     * Check if all items in prescription are dispensed
     */
    @Query("SELECT CASE WHEN COUNT(pi) = 0 THEN true ELSE false END FROM PrescriptionItem pi WHERE pi.prescriptionId = :prescriptionId AND pi.isDispensed = false AND pi.deletedAt IS NULL")
    boolean areAllItemsDispensed(@Param("prescriptionId") UUID prescriptionId);
}
