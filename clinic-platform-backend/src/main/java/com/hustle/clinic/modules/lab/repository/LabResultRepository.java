package com.hustle.clinic.modules.lab.repository;

import com.hustle.clinic.modules.lab.entity.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for LabResult entity
 */
@Repository
public interface LabResultRepository extends JpaRepository<LabResult, UUID> {

    /**
     * Find lab result by ID
     */
    Optional<LabResult> findById(UUID id);

    /**
     * Find lab result by lab order item ID
     */
    Optional<LabResult> findByLabOrderItemId(UUID labOrderItemId);

    /**
     * Check if lab order item has result
     */
    boolean existsByLabOrderItemId(UUID labOrderItemId);

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all lab results by patient and clinic
     * Note: Need to join through LabOrderItem -> LabOrder to get patientId and clinicId
     */
    java.util.List<LabResult> findByPatientIdAndClinicId(UUID patientId, UUID clinicId);
}
