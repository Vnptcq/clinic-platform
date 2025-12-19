package com.hustle.clinic.modules.lab.repository;

import com.hustle.clinic.modules.lab.entity.LabOrderItem;
import com.hustle.clinic.modules.lab.enums.LabTestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for LabOrderItem entity
 */
@Repository
public interface LabOrderItemRepository extends JpaRepository<LabOrderItem, UUID> {

    /**
     * Find lab order item by ID
     */
    Optional<LabOrderItem> findById(UUID id);

    /**
     * Find all lab order items for a lab order
     */
    List<LabOrderItem> findAllByLabOrderId(UUID labOrderId);

    /**
     * Find all lab order items by status
     */
    List<LabOrderItem> findAllByLabOrderIdAndStatus(UUID labOrderId, LabTestStatus status);

    /**
     * Check if all items in lab order are completed
     */
    boolean existsByLabOrderIdAndStatusNot(UUID labOrderId, LabTestStatus status);

    /**
     * Count items by status for a lab order
     */
    long countByLabOrderIdAndStatus(UUID labOrderId, LabTestStatus status);
}
