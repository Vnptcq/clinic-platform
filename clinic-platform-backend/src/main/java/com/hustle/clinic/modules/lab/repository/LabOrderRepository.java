package com.hustle.clinic.modules.lab.repository;

import com.hustle.clinic.modules.lab.entity.LabOrder;
import com.hustle.clinic.modules.lab.enums.LabOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for LabOrder entity
 */
@Repository
public interface LabOrderRepository extends JpaRepository<LabOrder, UUID> {

    /**
     * Find lab order by ID and clinic ID (multi-tenant scoping)
     */
    Optional<LabOrder> findByIdAndClinicId(UUID id, UUID clinicId);

    /**
     * Find all lab orders for a medical record
     */
    List<LabOrder> findAllByMedicalRecordIdAndClinicId(UUID medicalRecordId, UUID clinicId);

    /**
     * Find all lab orders by status
     */
    List<LabOrder> findAllByClinicIdAndStatus(UUID clinicId, LabOrderStatus status);

    /**
     * Find all lab orders ordered by a doctor
     */
    List<LabOrder> findAllByClinicIdAndOrderedBy(UUID clinicId, UUID orderedBy);

    /**
     * Check if medical record has any lab orders
     */
    boolean existsByMedicalRecordIdAndClinicId(UUID medicalRecordId, UUID clinicId);

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all lab orders by patient and clinic
     */
    List<LabOrder> findByPatientIdAndClinicId(UUID patientId, UUID clinicId);

    /**
     * Find lab orders by patient, clinic and status list
     */
    List<LabOrder> findByPatientIdAndClinicIdAndStatusIn(UUID patientId, UUID clinicId, List<String> statuses);

    /**
     * Count pending lab orders
     */
    long countByPatientIdAndClinicIdAndStatusIn(UUID patientId, UUID clinicId, List<String> statuses);
}
