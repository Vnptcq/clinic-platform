package com.hustle.clinic.modules.patient.controller;

import com.hustle.clinic.modules.patient.dto.*;
import com.hustle.clinic.modules.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for Patient operations
 */
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "APIs for managing patient records")
@SecurityRequirement(name = "bearerAuth")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @Operation(summary = "Create a new patient", 
               description = "Create a new patient with auto-generated medical record number")
    public ResponseEntity<PatientResponse> createPatient(
            @Valid @RequestBody CreatePatientRequest request) {
        PatientResponse response = patientService.createPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get patient by ID", 
               description = "Retrieve patient information by ID within clinic scope")
    public ResponseEntity<PatientResponse> getPatientById(
            @Parameter(description = "Patient ID") @PathVariable UUID id,
            @Parameter(description = "Clinic ID for scoping") @RequestParam UUID clinicId) {
        PatientResponse response = patientService.getPatientById(id, clinicId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Search patients", 
               description = "Search patients by keyword (name, MRN, phone) or get all patients in clinic")
    public ResponseEntity<List<PatientResponse>> searchPatients(
            @Parameter(description = "Search keyword (optional)") @RequestParam(required = false) String keyword,
            @Parameter(description = "Clinic ID for scoping") @RequestParam UUID clinicId) {
        List<PatientResponse> responses;
        if (keyword != null && !keyword.trim().isEmpty()) {
            responses = patientService.searchPatients(keyword, clinicId);
        } else {
            responses = patientService.getPatientsByClinicId(clinicId);
        }
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update patient information", 
               description = "Update patient information with partial updates supported")
    public ResponseEntity<PatientResponse> updatePatient(
            @Parameter(description = "Patient ID") @PathVariable UUID id,
            @Parameter(description = "Clinic ID for scoping") @RequestParam UUID clinicId,
            @Valid @RequestBody UpdatePatientRequest request) {
        PatientResponse response = patientService.updatePatient(id, clinicId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete patient", 
               description = "Soft delete a patient record")
    public ResponseEntity<Void> deletePatient(
            @Parameter(description = "Patient ID") @PathVariable UUID id,
            @Parameter(description = "Clinic ID for scoping") @RequestParam UUID clinicId) {
        patientService.deletePatient(id, clinicId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/link-user")
    @Operation(summary = "Link user to patient", 
               description = "Create a relationship between a user and a patient")
    public ResponseEntity<UserPatientResponse> linkUserToPatient(
            @Parameter(description = "Patient ID") @PathVariable UUID id,
            @Valid @RequestBody LinkUserPatientRequest request) {
        UserPatientResponse response = patientService.linkUserToPatient(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get patients by user ID", 
               description = "Get all patients linked to a user account")
    public ResponseEntity<List<UserPatientResponse>> getPatientsByUserId(
            @Parameter(description = "User ID") @PathVariable UUID userId) {
        List<UserPatientResponse> responses = patientService.getPatientsByUserId(userId);
        return ResponseEntity.ok(responses);
    }
}
