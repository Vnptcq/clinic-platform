package com.hustle.clinic.modules.patient.controller;

import com.hustle.clinic.modules.patient.dto.CreateInsuranceRequest;
import com.hustle.clinic.modules.patient.dto.InsuranceResponse;
import com.hustle.clinic.modules.patient.dto.UpdateInsuranceRequest;
import com.hustle.clinic.modules.patient.service.InsuranceService;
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
 * REST controller for Insurance operations
 */
@RestController
@RequestMapping("/api/v1/insurances")
@RequiredArgsConstructor
@Tag(name = "Insurance Management", description = "APIs for managing patient insurance records")
@SecurityRequirement(name = "bearerAuth")
public class InsuranceController {

    private final InsuranceService insuranceService;

    @PostMapping
    @Operation(summary = "Create a new insurance record", 
               description = "Create a new insurance record for a patient")
    public ResponseEntity<InsuranceResponse> createInsurance(
            @Valid @RequestBody CreateInsuranceRequest request) {
        InsuranceResponse response = insuranceService.createInsurance(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get insurance by ID", 
               description = "Retrieve insurance information by ID")
    public ResponseEntity<InsuranceResponse> getInsuranceById(
            @Parameter(description = "Insurance ID") @PathVariable UUID id) {
        InsuranceResponse response = insuranceService.getInsuranceById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get insurances by patient ID", 
               description = "Get all insurance records for a patient")
    public ResponseEntity<List<InsuranceResponse>> getInsurancesByPatientId(
            @Parameter(description = "Patient ID") @PathVariable UUID patientId,
            @Parameter(description = "Filter by valid insurances only") @RequestParam(required = false, defaultValue = "false") boolean validOnly) {
        List<InsuranceResponse> responses;
        if (validOnly) {
            responses = insuranceService.getValidInsurancesByPatientId(patientId);
        } else {
            responses = insuranceService.getInsurancesByPatientId(patientId);
        }
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/patient/{patientId}/primary")
    @Operation(summary = "Get primary insurance", 
               description = "Get the primary insurance record for a patient")
    public ResponseEntity<InsuranceResponse> getPrimaryInsurance(
            @Parameter(description = "Patient ID") @PathVariable UUID patientId) {
        InsuranceResponse response = insuranceService.getPrimaryInsuranceByPatientId(patientId);
        if (response == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update insurance information", 
               description = "Update insurance information with partial updates supported")
    public ResponseEntity<InsuranceResponse> updateInsurance(
            @Parameter(description = "Insurance ID") @PathVariable UUID id,
            @Valid @RequestBody UpdateInsuranceRequest request) {
        InsuranceResponse response = insuranceService.updateInsurance(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete insurance", 
               description = "Soft delete an insurance record")
    public ResponseEntity<Void> deleteInsurance(
            @Parameter(description = "Insurance ID") @PathVariable UUID id) {
        insuranceService.deleteInsurance(id);
        return ResponseEntity.noContent().build();
    }
}
