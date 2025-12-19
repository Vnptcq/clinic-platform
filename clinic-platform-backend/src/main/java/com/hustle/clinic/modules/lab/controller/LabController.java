package com.hustle.clinic.modules.lab.controller;

import com.hustle.clinic.modules.lab.dto.AddLabOrderItemRequest;
import com.hustle.clinic.modules.lab.dto.CreateLabOrderRequest;
import com.hustle.clinic.modules.lab.dto.EnterLabResultRequest;
import com.hustle.clinic.modules.lab.dto.LabOrderItemResponse;
import com.hustle.clinic.modules.lab.dto.LabOrderResponse;
import com.hustle.clinic.modules.lab.dto.LabResultResponse;
import com.hustle.clinic.modules.lab.dto.UpdateLabResultRequest;
import com.hustle.clinic.modules.lab.service.LabOrderService;
import com.hustle.clinic.modules.lab.service.LabResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for laboratory operations
 * 
 * Endpoints:
 * - Lab Order management (create, workflow transitions, verification)
 * - Lab Result management (enter, update, verification)
 * 
 * RBAC (TODO: implement when authentication added):
 * - Doctor: Create orders, verify orders, verify results
 * - Nurse/Lab Tech: Collect samples, enter results, process tests
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/lab")
@RequiredArgsConstructor
public class LabController {

    private final LabOrderService labOrderService;
    private final LabResultService labResultService;

    // TODO: Get clinic ID and user ID from SecurityContext when authentication is added
    private static final UUID MOCK_CLINIC_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID MOCK_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    // ==================== LAB ORDER ENDPOINTS ====================

    /**
     * Create new lab order for medical record
     * 
     * POST /api/v1/lab/medical-records/{medicalRecordId}/orders
     * 
     * RBAC: Doctor only
     */
    @PostMapping("/medical-records/{medicalRecordId}/orders")
    public ResponseEntity<LabOrderResponse> createLabOrder(
            @PathVariable UUID medicalRecordId,
            @Valid @RequestBody CreateLabOrderRequest request) {

        log.info("REST: Creating lab order for medical record: {}", medicalRecordId);

        LabOrderResponse response = labOrderService.createLabOrder(
            MOCK_CLINIC_ID, medicalRecordId, MOCK_USER_ID, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get lab order by ID
     * 
     * GET /api/v1/lab/orders/{labOrderId}
     */
    @GetMapping("/orders/{labOrderId}")
    public ResponseEntity<LabOrderResponse> getLabOrder(
            @PathVariable UUID labOrderId) {

        log.debug("REST: Getting lab order: {}", labOrderId);

        LabOrderResponse response = labOrderService.getLabOrderById(
            MOCK_CLINIC_ID, labOrderId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all lab orders for medical record
     * 
     * GET /api/v1/lab/medical-records/{medicalRecordId}/orders
     */
    @GetMapping("/medical-records/{medicalRecordId}/orders")
    public ResponseEntity<List<LabOrderResponse>> getLabOrdersByMedicalRecord(
            @PathVariable UUID medicalRecordId) {

        log.debug("REST: Getting lab orders for medical record: {}", medicalRecordId);

        List<LabOrderResponse> response = labOrderService
            .getLabOrdersByMedicalRecord(MOCK_CLINIC_ID, medicalRecordId);

        return ResponseEntity.ok(response);
    }

    /**
     * Add lab test item to existing order
     * 
     * POST /api/v1/lab/orders/{labOrderId}/items
     * 
     * RBAC: Doctor only
     * Validation: Order must NOT be verified
     */
    @PostMapping("/orders/{labOrderId}/items")
    public ResponseEntity<LabOrderItemResponse> addLabOrderItem(
            @PathVariable UUID labOrderId,
            @Valid @RequestBody AddLabOrderItemRequest request) {

        log.info("REST: Adding item to lab order: {}", labOrderId);

        LabOrderItemResponse response = labOrderService.addLabOrderItem(
            MOCK_CLINIC_ID, labOrderId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get lab order items for order
     * 
     * GET /api/v1/lab/orders/{labOrderId}/items
     */
    @GetMapping("/orders/{labOrderId}/items")
    public ResponseEntity<List<LabOrderItemResponse>> getLabOrderItems(
            @PathVariable UUID labOrderId) {

        log.debug("REST: Getting items for lab order: {}", labOrderId);

        List<LabOrderItemResponse> response = labOrderService.getLabOrderItems(
            MOCK_CLINIC_ID, labOrderId);

        return ResponseEntity.ok(response);
    }

    // ==================== LAB ORDER WORKFLOW ENDPOINTS ====================

    /**
     * Mark samples collected
     * 
     * POST /api/v1/lab/orders/{labOrderId}/collect
     * 
     * Transition: CREATED → COLLECTED
     * RBAC: Nurse/Lab Tech
     */
    @PostMapping("/orders/{labOrderId}/collect")
    public ResponseEntity<LabOrderResponse> collectSamples(
            @PathVariable UUID labOrderId) {

        log.info("REST: Collecting samples for lab order: {}", labOrderId);

        LabOrderResponse response = labOrderService.collectSamples(
            MOCK_CLINIC_ID, labOrderId);

        return ResponseEntity.ok(response);
    }

    /**
     * Start lab processing
     * 
     * POST /api/v1/lab/orders/{labOrderId}/process
     * 
     * Transition: COLLECTED → PROCESSING
     * RBAC: Lab Tech
     */
    @PostMapping("/orders/{labOrderId}/process")
    public ResponseEntity<LabOrderResponse> startProcessing(
            @PathVariable UUID labOrderId) {

        log.info("REST: Starting processing for lab order: {}", labOrderId);

        LabOrderResponse response = labOrderService.startProcessing(
            MOCK_CLINIC_ID, labOrderId);

        return ResponseEntity.ok(response);
    }

    /**
     * Complete lab order
     * 
     * POST /api/v1/lab/orders/{labOrderId}/complete
     * 
     * Transition: PROCESSING → COMPLETED
     * RBAC: Lab Tech
     */
    @PostMapping("/orders/{labOrderId}/complete")
    public ResponseEntity<LabOrderResponse> completeOrder(
            @PathVariable UUID labOrderId) {

        log.info("REST: Completing lab order: {}", labOrderId);

        LabOrderResponse response = labOrderService.completeOrder(
            MOCK_CLINIC_ID, labOrderId);

        return ResponseEntity.ok(response);
    }

    /**
     * Verify lab order (FINAL, IMMUTABLE)
     * 
     * POST /api/v1/lab/orders/{labOrderId}/verify
     * 
     * Transition: COMPLETED → VERIFIED
     * RBAC: Doctor only
     * CRITICAL: After verification, order becomes IMMUTABLE
     */
    @PostMapping("/orders/{labOrderId}/verify")
    public ResponseEntity<LabOrderResponse> verifyLabOrder(
            @PathVariable UUID labOrderId) {

        log.info("REST: Verifying lab order: {}", labOrderId);

        LabOrderResponse response = labOrderService.verifyLabOrder(
            MOCK_CLINIC_ID, labOrderId, MOCK_USER_ID);

        return ResponseEntity.ok(response);
    }

    // ==================== LAB RESULT ENDPOINTS ====================

    /**
     * Enter lab result for lab order item
     * 
     * POST /api/v1/lab/order-items/{labOrderItemId}/results
     * 
     * RBAC: Lab Tech
     */
    @PostMapping("/order-items/{labOrderItemId}/results")
    public ResponseEntity<LabResultResponse> enterLabResult(
            @PathVariable UUID labOrderItemId,
            @Valid @RequestBody EnterLabResultRequest request) {

        log.info("REST: Entering lab result for item: {}", labOrderItemId);

        LabResultResponse response = labResultService.enterLabResult(
            MOCK_CLINIC_ID, labOrderItemId, MOCK_USER_ID, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update lab result (before verification)
     * 
     * PUT /api/v1/lab/results/{labResultId}
     * 
     * RBAC: Lab Tech
     * Validation: Result must NOT be verified
     */
    @PutMapping("/results/{labResultId}")
    public ResponseEntity<LabResultResponse> updateLabResult(
            @PathVariable UUID labResultId,
            @Valid @RequestBody UpdateLabResultRequest request) {

        log.info("REST: Updating lab result: {}", labResultId);

        LabResultResponse response = labResultService.updateLabResult(
            MOCK_CLINIC_ID, labResultId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Verify lab result (FINAL, IMMUTABLE)
     * 
     * POST /api/v1/lab/results/{labResultId}/verify
     * 
     * RBAC: Doctor only
     * CRITICAL: After verification, result becomes IMMUTABLE
     * SIDE EFFECT: Updates LabOrderItem status to COMPLETED
     * SIDE EFFECT: If all items completed, updates LabOrder to COMPLETED
     */
    @PostMapping("/results/{labResultId}/verify")
    public ResponseEntity<LabResultResponse> verifyLabResult(
            @PathVariable UUID labResultId) {

        log.info("REST: Verifying lab result: {}", labResultId);

        LabResultResponse response = labResultService.verifyLabResult(
            MOCK_CLINIC_ID, labResultId, MOCK_USER_ID);

        return ResponseEntity.ok(response);
    }

    /**
     * Get lab result by lab order item ID
     * 
     * GET /api/v1/lab/order-items/{labOrderItemId}/results
     */
    @GetMapping("/order-items/{labOrderItemId}/results")
    public ResponseEntity<LabResultResponse> getLabResultByItem(
            @PathVariable UUID labOrderItemId) {

        log.debug("REST: Getting lab result for item: {}", labOrderItemId);

        LabResultResponse response = labResultService.getLabResultByItem(
            MOCK_CLINIC_ID, labOrderItemId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get lab result by result ID
     * 
     * GET /api/v1/lab/results/{labResultId}
     */
    @GetMapping("/results/{labResultId}")
    public ResponseEntity<LabResultResponse> getLabResult(
            @PathVariable UUID labResultId) {

        log.debug("REST: Getting lab result: {}", labResultId);

        LabResultResponse response = labResultService.getLabResultById(
            MOCK_CLINIC_ID, labResultId);

        return ResponseEntity.ok(response);
    }
}
