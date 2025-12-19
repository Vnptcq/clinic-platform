package com.hustle.clinic.modules.clinic.controller;

import com.hustle.clinic.modules.clinic.dto.CreateDepartmentRequest;
import com.hustle.clinic.modules.clinic.dto.DepartmentResponse;
import com.hustle.clinic.modules.clinic.dto.UpdateDepartmentRequest;
import com.hustle.clinic.modules.clinic.service.DepartmentService;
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
 * REST controller for department management
 */
@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Department Management", description = "APIs for managing clinic departments")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentController {
    
    private final DepartmentService departmentService;
    
    @PostMapping
    @Operation(summary = "Create new department", description = "Creates a new department within a clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Department created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or duplicate department code"),
        @ApiResponse(responseCode = "404", description = "Clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<DepartmentResponse> createDepartment(
        @Valid @RequestBody CreateDepartmentRequest request
    ) {
        DepartmentResponse response = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID", description = "Retrieves department details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Department found"),
        @ApiResponse(responseCode = "404", description = "Department not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<DepartmentResponse> getDepartmentById(
        @Parameter(description = "Department UUID", required = true)
        @PathVariable UUID id
    ) {
        DepartmentResponse response = departmentService.getDepartmentById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get departments by clinic", description = "Retrieves all departments for a specific clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Departments retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<DepartmentResponse>> getDepartmentsByClinic(
        @Parameter(description = "Clinic UUID", required = true)
        @RequestParam UUID clinicId
    ) {
        List<DepartmentResponse> response = departmentService.getDepartmentsByClinicId(clinicId);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update department", description = "Updates department information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Department updated successfully"),
        @ApiResponse(responseCode = "404", description = "Department not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<DepartmentResponse> updateDepartment(
        @Parameter(description = "Department UUID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateDepartmentRequest request
    ) {
        DepartmentResponse response = departmentService.updateDepartment(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete department", description = "Soft deletes a department")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Department deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Department not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<Void> deleteDepartment(
        @Parameter(description = "Department UUID", required = true)
        @PathVariable UUID id
    ) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
