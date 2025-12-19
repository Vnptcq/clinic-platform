package com.hustle.clinic.modules.medical.controller;

import com.hustle.clinic.modules.medical.dto.*;
import com.hustle.clinic.modules.medical.service.MedicalRecordService;
import com.hustle.clinic.modules.service.service.MedicalServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Medical Record operations
 * Enforces immutability for finalized records
 * 
 * Phase 4.2 Update: Medical services now use ServiceCatalog with price snapshot
 */
@RestController
@RequestMapping("/api/v1/medical-records")
@RequiredArgsConstructor
@Tag(name = "Medical Records", description = "Electronic Medical Records (EMR) API with immutability enforcement")
@SecurityRequirement(name = "bearerAuth")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final MedicalServiceService medicalServiceService;

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping
    @Operation(
        summary = "Create medical record",
        description = "Create a new medical record. Appointment must be COMPLETED. Only editable when is_finalized = false."
    )
    public ResponseEntity<MedicalRecordResponse> createMedicalRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID userId,
        @Valid @RequestBody CreateMedicalRecordRequest request
    ) {
        MedicalRecordResponse response = medicalRecordService.createMedicalRecord(clinicId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @PutMapping("/{id}")
    @Operation(
        summary = "Update medical record",
        description = "Update a medical record. Only works when is_finalized = false. Once finalized, no updates allowed."
    )
    public ResponseEntity<MedicalRecordResponse> updateMedicalRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID userId,
        @PathVariable UUID id,
        @Valid @RequestBody UpdateMedicalRecordRequest request
    ) {
        MedicalRecordResponse response = medicalRecordService.updateMedicalRecord(clinicId, id, userId, request);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{id}/finalize")
    @Operation(
        summary = "Finalize medical record",
        description = "Finalize a medical record. Generates SHA-256 hash and sets is_finalized = true. After this, no updates/deletes allowed."
    )
    public ResponseEntity<MedicalRecordResponse> finalizeMedicalRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID userId,
        @PathVariable UUID id
    ) {
        MedicalRecordResponse response = medicalRecordService.finalizeMedicalRecord(clinicId, id, userId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(
        summary = "Get medical record by ID",
        description = "Get medical record details. Automatically verifies hash for finalized records."
    )
    public ResponseEntity<MedicalRecordResponse> getMedicalRecordById(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        MedicalRecordResponse response = medicalRecordService.getMedicalRecordById(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/patient/{patientId}")
    @Operation(
        summary = "Get medical records by patient",
        description = "Get all medical records for a patient. Ordered by creation date descending."
    )
    public ResponseEntity<List<MedicalRecordResponse>> getMedicalRecordsByPatient(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID patientId
    ) {
        List<MedicalRecordResponse> responses = medicalRecordService.getMedicalRecordsByPatient(clinicId, patientId);
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/doctor/{doctorId}")
    @Operation(
        summary = "Get medical records by doctor",
        description = "Get all medical records created by a doctor. Ordered by creation date descending."
    )
    public ResponseEntity<List<MedicalRecordResponse>> getMedicalRecordsByDoctor(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID doctorId
    ) {
        List<MedicalRecordResponse> responses = medicalRecordService.getMedicalRecordsByDoctor(clinicId, doctorId);
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete medical record",
        description = "Soft delete a medical record. Only works when is_finalized = false. Cannot delete finalized records."
    )
    public ResponseEntity<Void> deleteMedicalRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID userId,
        @PathVariable UUID id
    ) {
        medicalRecordService.deleteMedicalRecord(clinicId, id, userId);
        return ResponseEntity.noContent().build();
    }

    // === Medical Services Endpoints (Phase 4.2 - ServiceCatalog integration) ===

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{medicalRecordId}/services")
    @Operation(
        summary = "Add service to medical record with price snapshot",
        description = "Add a service from ServiceCatalog to medical record. System automatically snapshots current effective price based on serviceCatalogId + priceType. Only works when record is not finalized. Validates RBAC for controlled services."
    )
    public ResponseEntity<MedicalServiceResponse> addServiceToRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID medicalRecordId,
        @Valid @RequestBody AddMedicalServiceRequest request
    ) {
        MedicalServiceResponse response = medicalServiceService.addMedicalService(
            clinicId, medicalRecordId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{medicalRecordId}/services")
    @Operation(
        summary = "Get services for medical record",
        description = "Get all services with snapshot prices for a medical record."
    )
    public ResponseEntity<List<MedicalServiceResponse>> getServicesForRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID medicalRecordId
    ) {
        List<MedicalServiceResponse> responses = medicalServiceService.getMedicalServicesByRecord(
            clinicId, medicalRecordId);
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasRole('DOCTOR')")
    @DeleteMapping("/services/{id}")
    @Operation(
        summary = "Remove service from medical record",
        description = "Remove a service. Only works when medical record is not finalized."
    )
    public ResponseEntity<Void> removeServiceFromRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        medicalServiceService.removeMedicalService(clinicId, id);
        return ResponseEntity.noContent().build();
    }

    // === Medical Attachments Endpoints ===

    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{medicalRecordId}/attachments")
    @Operation(
        summary = "Add attachment to medical record",
        description = "Add a file attachment (IMAGE/PDF/DICOM) to a medical record. Only works when record is not finalized."
    )
    public ResponseEntity<MedicalAttachmentResponse> addAttachmentToRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID medicalRecordId,
        @Valid @RequestBody AddMedicalAttachmentRequest request
    ) {
        MedicalAttachmentResponse response = medicalRecordService.addAttachmentToRecord(clinicId, medicalRecordId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{medicalRecordId}/attachments")
    @Operation(
        summary = "Get attachments for medical record",
        description = "Get all file attachments for a medical record."
    )
    public ResponseEntity<List<MedicalAttachmentResponse>> getAttachmentsForRecord(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID medicalRecordId
    ) {
        List<MedicalAttachmentResponse> responses = medicalRecordService.getAttachmentsForRecord(clinicId, medicalRecordId);
        return ResponseEntity.ok(responses);
    }
}
