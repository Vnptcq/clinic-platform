package com.hustle.clinic.modules.clinic.controller;

import com.hustle.clinic.modules.clinic.dto.ClinicResponse;
import com.hustle.clinic.modules.clinic.dto.CreateClinicRequest;
import com.hustle.clinic.modules.clinic.dto.UpdateClinicRequest;
import com.hustle.clinic.modules.clinic.service.ClinicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
 * REST controller for clinic management
 */
@RestController
@RequestMapping("/api/v1/clinics")
@RequiredArgsConstructor
@Tag(name = "Clinic Management", description = "APIs for managing clinics (multi-tenant root entities)")
@SecurityRequirement(name = "bearerAuth")
public class ClinicController {
    
    private final ClinicService clinicService;
    
    @PostMapping
    @Operation(summary = "Create new clinic", description = "Creates a new clinic with unique code")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Clinic created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or duplicate clinic code"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<ClinicResponse> createClinic(
        @Valid @RequestBody CreateClinicRequest request
    ) {
        ClinicResponse response = clinicService.createClinic(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get clinic by ID", description = "Retrieves clinic details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Clinic found"),
        @ApiResponse(responseCode = "404", description = "Clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ClinicResponse> getClinicById(
        @Parameter(description = "Clinic UUID", required = true)
        @PathVariable UUID id
    ) {
        ClinicResponse response = clinicService.getClinicById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/code/{code}")
    @Operation(summary = "Get clinic by code", description = "Retrieves clinic details by unique code")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Clinic found"),
        @ApiResponse(responseCode = "404", description = "Clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ClinicResponse> getClinicByCode(
        @Parameter(description = "Clinic code", required = true)
        @PathVariable String code
    ) {
        ClinicResponse response = clinicService.getClinicByCode(code);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get all clinics", description = "Retrieves list of all active clinics")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Clinics retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<ClinicResponse>> getAllClinics() {
        List<ClinicResponse> response = clinicService.getAllClinics();
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update clinic", description = "Updates clinic information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Clinic updated successfully"),
        @ApiResponse(responseCode = "404", description = "Clinic not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<ClinicResponse> updateClinic(
        @Parameter(description = "Clinic UUID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateClinicRequest request
    ) {
        ClinicResponse response = clinicService.updateClinic(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete clinic", description = "Soft deletes a clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Clinic deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<Void> deleteClinic(
        @Parameter(description = "Clinic UUID", required = true)
        @PathVariable UUID id
    ) {
        clinicService.deleteClinic(id);
        return ResponseEntity.noContent().build();
    }
}
