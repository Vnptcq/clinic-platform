package com.hustle.clinic.modules.lab.service;

import com.hustle.clinic.modules.lab.dto.AddLabOrderItemRequest;
import com.hustle.clinic.modules.lab.dto.CreateLabOrderRequest;
import com.hustle.clinic.modules.lab.dto.LabOrderItemResponse;
import com.hustle.clinic.modules.lab.dto.LabOrderResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for lab order operations
 * 
 * Handles laboratory test ordering workflow with strict status transitions
 */
public interface LabOrderService {

    /**
     * Create a new lab order for a medical record
     * 
     * CRITICAL VALIDATIONS:
     * 1. MedicalRecord must NOT be finalized
     * 2. orderedBy must be Doctor role
     * 3. Each item's ServiceCatalog must have service_type = LAB
     * 4. Each item automatically creates MedicalService with price snapshot
     * 
     * @param clinicId the clinic ID
     * @param medicalRecordId the medical record ID
     * @param orderedBy the doctor ID who ordered
     * @param request the lab order creation request
     * @return created lab order with items
     */
    LabOrderResponse createLabOrder(UUID clinicId, UUID medicalRecordId, 
                                    UUID orderedBy, CreateLabOrderRequest request);

    /**
     * Add lab test item to existing lab order
     * 
     * VALIDATIONS:
     * - LabOrder must NOT be VERIFIED
     * - ServiceCatalog.service_type must be LAB
     * - Creates MedicalService with price snapshot
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @param request the item request
     * @return created lab order item
     */
    LabOrderItemResponse addLabOrderItem(UUID clinicId, UUID labOrderId, 
                                        AddLabOrderItemRequest request);

    /**
     * Mark lab order as COLLECTED (samples collected)
     * 
     * Transition: CREATED → COLLECTED
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @return updated lab order
     */
    LabOrderResponse collectSamples(UUID clinicId, UUID labOrderId);

    /**
     * Mark lab order as PROCESSING (lab technician started)
     * 
     * Transition: COLLECTED → PROCESSING
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @return updated lab order
     */
    LabOrderResponse startProcessing(UUID clinicId, UUID labOrderId);

    /**
     * Mark lab order as COMPLETED (all tests done)
     * 
     * Transition: PROCESSING → COMPLETED
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @return updated lab order
     */
    LabOrderResponse completeOrder(UUID clinicId, UUID labOrderId);

    /**
     * Verify lab order (FINAL, IMMUTABLE)
     * 
     * Transition: COMPLETED → VERIFIED
     * 
     * CRITICAL:
     * - verifiedBy must be Doctor role
     * - After verification, NO modifications allowed
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @param verifiedBy the doctor ID who verified
     * @return verified lab order
     */
    LabOrderResponse verifyLabOrder(UUID clinicId, UUID labOrderId, UUID verifiedBy);

    /**
     * Get lab order by ID
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @return lab order with all items and results
     */
    LabOrderResponse getLabOrderById(UUID clinicId, UUID labOrderId);

    /**
     * Get all lab orders for a medical record
     * 
     * @param clinicId the clinic ID
     * @param medicalRecordId the medical record ID
     * @return list of lab orders
     */
    List<LabOrderResponse> getLabOrdersByMedicalRecord(UUID clinicId, UUID medicalRecordId);

    /**
     * Get lab order items for a lab order
     * 
     * @param clinicId the clinic ID
     * @param labOrderId the lab order ID
     * @return list of lab order items with results
     */
    List<LabOrderItemResponse> getLabOrderItems(UUID clinicId, UUID labOrderId);
}
