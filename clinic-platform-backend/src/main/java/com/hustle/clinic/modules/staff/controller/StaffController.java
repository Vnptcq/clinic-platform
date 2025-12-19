package com.hustle.clinic.modules.staff.controller;

import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.modules.staff.dto.*;
import com.hustle.clinic.modules.staff.service.StaffService;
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
 * REST controller for staff management
 */
@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
@Tag(name = "Staff Management", description = "APIs for managing clinic staff assignments")
@SecurityRequirement(name = "bearerAuth")
public class StaffController {
    
    private final StaffService staffService;
    
    @PostMapping
    @Operation(summary = "Create new staff assignment", description = "Creates a new staff assignment for a user at a clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Staff created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or duplicate assignment"),
        @ApiResponse(responseCode = "404", description = "User or clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<StaffResponse> createStaff(
        @Valid @RequestBody CreateStaffRequest request
    ) {
        StaffResponse response = staffService.createStaff(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/doctors")
    @Operation(summary = "Create new doctor", description = "Creates a new doctor assignment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Doctor created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or duplicate assignment"),
        @ApiResponse(responseCode = "404", description = "User or clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<DoctorResponse> createDoctor(
        @Valid @RequestBody CreateDoctorRequest request
    ) {
        DoctorResponse response = staffService.createDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/nurses")
    @Operation(summary = "Create new nurse", description = "Creates a new nurse assignment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Nurse created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or duplicate assignment"),
        @ApiResponse(responseCode = "404", description = "User or clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<NurseResponse> createNurse(
        @Valid @RequestBody CreateNurseRequest request
    ) {
        NurseResponse response = staffService.createNurse(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get staff by ID", description = "Retrieves staff details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Staff found"),
        @ApiResponse(responseCode = "404", description = "Staff not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<StaffResponse> getStaffById(
        @Parameter(description = "Staff UUID", required = true)
        @PathVariable UUID id
    ) {
        StaffResponse response = staffService.getStaffById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/doctors/{id}")
    @Operation(summary = "Get doctor by ID", description = "Retrieves doctor details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Doctor found"),
        @ApiResponse(responseCode = "404", description = "Doctor not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<DoctorResponse> getDoctorById(
        @Parameter(description = "Doctor UUID", required = true)
        @PathVariable UUID id
    ) {
        DoctorResponse response = staffService.getDoctorById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/nurses/{id}")
    @Operation(summary = "Get nurse by ID", description = "Retrieves nurse details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Nurse found"),
        @ApiResponse(responseCode = "404", description = "Nurse not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<NurseResponse> getNurseById(
        @Parameter(description = "Nurse UUID", required = true)
        @PathVariable UUID id
    ) {
        NurseResponse response = staffService.getNurseById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get staff by clinic", description = "Retrieves all staff for a specific clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Staff retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<StaffResponse>> getStaffByClinic(
        @Parameter(description = "Clinic UUID", required = true)
        @RequestParam UUID clinicId
    ) {
        List<StaffResponse> response = staffService.getStaffByClinicId(clinicId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/doctors")
    @Operation(summary = "Get doctors by clinic", description = "Retrieves all doctors for a specific clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Doctors retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<DoctorResponse>> getDoctorsByClinic(
        @Parameter(description = "Clinic UUID", required = true)
        @RequestParam UUID clinicId
    ) {
        List<DoctorResponse> response = staffService.getDoctorsByClinicId(clinicId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/nurses")
    @Operation(summary = "Get nurses by clinic", description = "Retrieves all nurses for a specific clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Nurses retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<NurseResponse>> getNursesByClinic(
        @Parameter(description = "Clinic UUID", required = true)
        @RequestParam UUID clinicId
    ) {
        List<NurseResponse> response = staffService.getNursesByClinicId(clinicId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update staff", description = "Updates staff information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Staff updated successfully"),
        @ApiResponse(responseCode = "404", description = "Staff not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<StaffResponse> updateStaff(
        @Parameter(description = "Staff UUID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateStaffRequest request
    ) {
        StaffResponse response = staffService.updateStaff(id, request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "Update staff status", description = "Updates staff employment status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Staff not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<StaffResponse> updateStaffStatus(
        @Parameter(description = "Staff UUID", required = true)
        @PathVariable UUID id,
        @Parameter(description = "New employment status", required = true)
        @RequestParam EmploymentStatus status
    ) {
        StaffResponse response = staffService.updateStaffStatus(id, status);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete staff", description = "Soft deletes a staff assignment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Staff deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Staff not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<Void> deleteStaff(
        @Parameter(description = "Staff UUID", required = true)
        @PathVariable UUID id
    ) {
        staffService.deleteStaff(id);
        return ResponseEntity.noContent().build();
    }
}
