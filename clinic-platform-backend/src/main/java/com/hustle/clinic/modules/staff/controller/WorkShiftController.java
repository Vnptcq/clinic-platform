package com.hustle.clinic.modules.staff.controller;

import com.hustle.clinic.modules.staff.dto.CreateWorkShiftRequest;
import com.hustle.clinic.modules.staff.dto.UpdateWorkShiftRequest;
import com.hustle.clinic.modules.staff.dto.WorkShiftResponse;
import com.hustle.clinic.modules.staff.service.WorkShiftService;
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

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for work shift management
 */
@RestController
@RequestMapping("/api/v1/work-shifts")
@RequiredArgsConstructor
@Tag(name = "Work Shift Management", description = "APIs for managing staff work shifts and availability")
@SecurityRequirement(name = "bearerAuth")
public class WorkShiftController {
    
    private final WorkShiftService workShiftService;
    
    @PostMapping
    @Operation(summary = "Create new work shift", description = "Creates a new recurring work shift for a staff member")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Work shift created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or overlapping shift"),
        @ApiResponse(responseCode = "404", description = "Staff not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<WorkShiftResponse> createWorkShift(
        @Valid @RequestBody CreateWorkShiftRequest request
    ) {
        WorkShiftResponse response = workShiftService.createWorkShift(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get work shift by ID", description = "Retrieves work shift details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Work shift found"),
        @ApiResponse(responseCode = "404", description = "Work shift not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<WorkShiftResponse> getWorkShiftById(
        @Parameter(description = "WorkShift UUID", required = true)
        @PathVariable UUID id
    ) {
        WorkShiftResponse response = workShiftService.getWorkShiftById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get work shifts", description = "Retrieves work shifts by staff or clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Work shifts retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Staff or clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<WorkShiftResponse>> getWorkShifts(
        @Parameter(description = "Staff UUID (optional)")
        @RequestParam(required = false) UUID staffId,
        @Parameter(description = "Clinic UUID (optional)")
        @RequestParam(required = false) UUID clinicId,
        @Parameter(description = "Day of week filter (optional, only with staffId)")
        @RequestParam(required = false) DayOfWeek dayOfWeek
    ) {
        if (staffId != null && dayOfWeek != null) {
            List<WorkShiftResponse> response = workShiftService.getWorkShiftsByStaffIdAndDay(staffId, dayOfWeek);
            return ResponseEntity.ok(response);
        } else if (staffId != null) {
            List<WorkShiftResponse> response = workShiftService.getWorkShiftsByStaffId(staffId);
            return ResponseEntity.ok(response);
        } else if (clinicId != null) {
            List<WorkShiftResponse> response = workShiftService.getWorkShiftsByClinicId(clinicId);
            return ResponseEntity.ok(response);
        } else {
            throw new IllegalArgumentException("Either staffId or clinicId must be provided");
        }
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update work shift", description = "Updates work shift information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Work shift updated successfully"),
        @ApiResponse(responseCode = "404", description = "Work shift not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request or would create overlap"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<WorkShiftResponse> updateWorkShift(
        @Parameter(description = "WorkShift UUID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateWorkShiftRequest request
    ) {
        WorkShiftResponse response = workShiftService.updateWorkShift(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete work shift", description = "Soft deletes a work shift")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Work shift deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Work shift not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<Void> deleteWorkShift(
        @Parameter(description = "WorkShift UUID", required = true)
        @PathVariable UUID id
    ) {
        workShiftService.deleteWorkShift(id);
        return ResponseEntity.noContent().build();
    }
}
