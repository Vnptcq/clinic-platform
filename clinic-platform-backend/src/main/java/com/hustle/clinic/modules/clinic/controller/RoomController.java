package com.hustle.clinic.modules.clinic.controller;

import com.hustle.clinic.modules.clinic.dto.CreateRoomRequest;
import com.hustle.clinic.modules.clinic.dto.RoomResponse;
import com.hustle.clinic.modules.clinic.dto.UpdateRoomRequest;
import com.hustle.clinic.modules.clinic.service.RoomService;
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
 * REST controller for room management
 */
@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "APIs for managing clinic rooms")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {
    
    private final RoomService roomService;
    
    @PostMapping
    @Operation(summary = "Create new room", description = "Creates a new room within a department")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Room created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or duplicate room number"),
        @ApiResponse(responseCode = "404", description = "Department not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<RoomResponse> createRoom(
        @Valid @RequestBody CreateRoomRequest request
    ) {
        RoomResponse response = roomService.createRoom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID", description = "Retrieves room details by UUID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Room found"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<RoomResponse> getRoomById(
        @Parameter(description = "Room UUID", required = true)
        @PathVariable UUID id
    ) {
        RoomResponse response = roomService.getRoomById(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "Get rooms by filter", description = "Retrieves rooms by department or clinic")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Rooms retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Department or clinic not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<RoomResponse>> getRooms(
        @Parameter(description = "Department UUID (optional)")
        @RequestParam(required = false) UUID departmentId,
        @Parameter(description = "Clinic UUID (optional)")
        @RequestParam(required = false) UUID clinicId
    ) {
        if (departmentId != null) {
            List<RoomResponse> response = roomService.getRoomsByDepartmentId(departmentId);
            return ResponseEntity.ok(response);
        } else if (clinicId != null) {
            List<RoomResponse> response = roomService.getRoomsByClinicId(clinicId);
            return ResponseEntity.ok(response);
        } else {
            throw new IllegalArgumentException("Either departmentId or clinicId must be provided");
        }
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update room", description = "Updates room information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Room updated successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<RoomResponse> updateRoom(
        @Parameter(description = "Room UUID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateRoomRequest request
    ) {
        RoomResponse response = roomService.updateRoom(id, request);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete room", description = "Soft deletes a room")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Room deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<Void> deleteRoom(
        @Parameter(description = "Room UUID", required = true)
        @PathVariable UUID id
    ) {
        roomService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }
}
