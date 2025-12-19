package com.hustle.clinic.modules.prescription.controller;

import com.hustle.clinic.modules.prescription.dto.AddPrescriptionItemRequest;
import com.hustle.clinic.modules.prescription.dto.CancelPrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.CreatePrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.DispensePrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.PrescriptionItemResponse;
import com.hustle.clinic.modules.prescription.dto.PrescriptionResponse;
import com.hustle.clinic.modules.prescription.dto.UpdatePrescriptionItemRequest;
import com.hustle.clinic.modules.prescription.service.PrescriptionDispenseService;
import com.hustle.clinic.modules.prescription.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Prescription Management
 * 
 * WORKFLOW:
 * 1. Doctor creates prescription (DRAFT) for medical record
 * 2. Doctor adds/updates/deletes medication items (only when DRAFT)
 * 3. Doctor issues prescription (DRAFT → ISSUED, IMMUTABLE)
 * 4. Pharmacist dispenses prescription (ISSUED → DISPENSED, FINAL)
 * 5. Doctor can cancel prescription (before DISPENSED)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final PrescriptionDispenseService prescriptionDispenseService;

    /**
     * Create new prescription for medical record
     * 
     * Status: DRAFT
     * Role: Doctor
     * 
     * POST /api/v1/prescriptions/medical-records/{medicalRecordId}
     */
    @PostMapping("/medical-records/{medicalRecordId}")
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestHeader("X-User-ID") UUID prescribedBy, // TODO: Get from JWT when auth is implemented
            @PathVariable UUID medicalRecordId,
            @Valid @RequestBody CreatePrescriptionRequest request) {
        
        log.info("POST /api/v1/prescriptions/medical-records/{} - Creating prescription, prescribedBy: {}",
            medicalRecordId, prescribedBy);

        PrescriptionResponse response = prescriptionService.createPrescription(
            clinicId, medicalRecordId, prescribedBy, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get prescription by ID
     * 
     * GET /api/v1/prescriptions/{prescriptionId}
     */
    @GetMapping("/{prescriptionId}")
    public ResponseEntity<PrescriptionResponse> getPrescription(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID prescriptionId) {
        
        log.debug("GET /api/v1/prescriptions/{}", prescriptionId);

        PrescriptionResponse response = prescriptionService.getPrescriptionById(
            clinicId, prescriptionId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get prescription by medical record ID
     * 
     * GET /api/v1/prescriptions/medical-records/{medicalRecordId}
     */
    @GetMapping("/medical-records/{medicalRecordId}")
    public ResponseEntity<PrescriptionResponse> getPrescriptionByMedicalRecord(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID medicalRecordId) {
        
        log.debug("GET /api/v1/prescriptions/medical-records/{}", medicalRecordId);

        PrescriptionResponse response = prescriptionService.getPrescriptionByMedicalRecord(
            clinicId, medicalRecordId);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Add medication item to prescription
     * 
     * Only allowed when status = DRAFT
     * Role: Doctor
     * 
     * POST /api/v1/prescriptions/{prescriptionId}/items
     */
    @PostMapping("/{prescriptionId}/items")
    public ResponseEntity<PrescriptionItemResponse> addPrescriptionItem(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID prescriptionId,
            @Valid @RequestBody AddPrescriptionItemRequest request) {
        
        log.info("POST /api/v1/prescriptions/{}/items - Adding item, service: {}",
            prescriptionId, request.serviceCatalogId());

        PrescriptionItemResponse response = prescriptionService.addPrescriptionItem(
            clinicId, prescriptionId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Update prescription item
     * 
     * Only allowed when prescription status = DRAFT
     * Role: Doctor
     * 
     * PUT /api/v1/prescriptions/items/{itemId}
     */
    @PutMapping("/items/{itemId}")
    public ResponseEntity<PrescriptionItemResponse> updatePrescriptionItem(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdatePrescriptionItemRequest request) {
        
        log.info("PUT /api/v1/prescriptions/items/{} - Updating item", itemId);

        PrescriptionItemResponse response = prescriptionService.updatePrescriptionItem(
            clinicId, itemId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete prescription item
     * 
     * Only allowed when prescription status = DRAFT
     * Role: Doctor
     * 
     * DELETE /api/v1/prescriptions/items/{itemId}
     */
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deletePrescriptionItem(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID itemId) {
        
        log.info("DELETE /api/v1/prescriptions/items/{} - Deleting item", itemId);

        prescriptionService.deletePrescriptionItem(clinicId, itemId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Issue prescription (DRAFT → ISSUED)
     * 
     * After issuing, prescription content becomes IMMUTABLE
     * Role: Doctor
     * 
     * POST /api/v1/prescriptions/{prescriptionId}/issue
     */
    @PostMapping("/{prescriptionId}/issue")
    public ResponseEntity<PrescriptionResponse> issuePrescription(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestHeader("X-User-ID") UUID issuedBy, // TODO: Get from JWT when auth is implemented
            @PathVariable UUID prescriptionId) {
        
        log.info("POST /api/v1/prescriptions/{}/issue - Issuing prescription, issuedBy: {}",
            prescriptionId, issuedBy);

        PrescriptionResponse response = prescriptionService.issuePrescription(
            clinicId, prescriptionId, issuedBy);

        return ResponseEntity.ok(response);
    }

    /**
     * Cancel prescription
     * 
     * Can be cancelled before DISPENSED
     * Reason is REQUIRED
     * Role: Doctor
     * 
     * POST /api/v1/prescriptions/{prescriptionId}/cancel
     */
    @PostMapping("/{prescriptionId}/cancel")
    public ResponseEntity<PrescriptionResponse> cancelPrescription(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID prescriptionId,
            @Valid @RequestBody CancelPrescriptionRequest request) {
        
        log.info("POST /api/v1/prescriptions/{}/cancel - Cancelling prescription, reason: {}",
            prescriptionId, request.reason());

        PrescriptionResponse response = prescriptionService.cancelPrescription(
            clinicId, prescriptionId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Dispense prescription (ISSUED → DISPENSED)
     * 
     * Marks all prescription items as dispensed
     * This is FINAL state - no further modifications allowed
     * Role: Pharmacist
     * 
     * POST /api/v1/prescriptions/{prescriptionId}/dispense
     */
    @PostMapping("/{prescriptionId}/dispense")
    public ResponseEntity<PrescriptionResponse> dispensePrescription(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestHeader("X-User-ID") UUID dispensedBy, // TODO: Get from JWT when auth is implemented
            @PathVariable UUID prescriptionId,
            @Valid @RequestBody(required = false) DispensePrescriptionRequest request) {
        
        log.info("POST /api/v1/prescriptions/{}/dispense - Dispensing prescription, dispensedBy: {}",
            prescriptionId, dispensedBy);

        PrescriptionResponse response = prescriptionDispenseService.dispensePrescription(
            clinicId, prescriptionId, dispensedBy);

        return ResponseEntity.ok(response);
    }

    /**
     * Get prescriptions ready for dispensing (ISSUED status)
     * 
     * Role: Pharmacist
     * 
     * GET /api/v1/prescriptions/ready-for-dispensing
     */
    @GetMapping("/ready-for-dispensing")
    public ResponseEntity<List<PrescriptionResponse>> getPrescriptionsReadyForDispensing(
            @RequestHeader("X-Clinic-ID") UUID clinicId) {
        
        log.debug("GET /api/v1/prescriptions/ready-for-dispensing");

        List<PrescriptionResponse> responses = prescriptionDispenseService
            .getPrescriptionsReadyForDispensing(clinicId);

        return ResponseEntity.ok(responses);
    }
}
