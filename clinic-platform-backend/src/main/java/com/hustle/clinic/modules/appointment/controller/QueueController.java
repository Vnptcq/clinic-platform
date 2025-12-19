package com.hustle.clinic.modules.appointment.controller;

import com.hustle.clinic.modules.appointment.dto.QueueResponse;
import com.hustle.clinic.modules.appointment.dto.UpdateQueueNotesRequest;
import com.hustle.clinic.modules.appointment.service.QueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for Queue operations
 */
@RestController
@RequestMapping("/api/queues")
@RequiredArgsConstructor
@Tag(name = "Queues", description = "Queue management endpoints")
public class QueueController {

    private final QueueService queueService;

    @Operation(summary = "Get queue by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Queue found"),
        @ApiResponse(responseCode = "404", description = "Queue not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<QueueResponse> getQueueById(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue ID", required = true)
        @PathVariable UUID id
    ) {
        QueueResponse response = queueService.getQueueById(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get queue by appointment ID")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<QueueResponse> getQueueByAppointmentId(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID appointmentId
    ) {
        QueueResponse response = queueService.getQueueByAppointmentId(clinicId, appointmentId);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get queues by date",
        description = "Get all queues for a specific date, ordered by queue number"
    )
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/date/{date}")
    public ResponseEntity<List<QueueResponse>> getQueuesByDate(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue date (YYYY-MM-DD)", required = true)
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<QueueResponse> response = queueService.getQueuesByDate(clinicId, date);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get waiting queues by date",
        description = "Get all waiting queues for a specific date, ordered by queue number"
    )
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/date/{date}/waiting")
    public ResponseEntity<List<QueueResponse>> getWaitingQueuesByDate(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue date (YYYY-MM-DD)", required = true)
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<QueueResponse> response = queueService.getWaitingQueuesByDate(clinicId, date);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Call queue",
        description = "Call patient in queue. Status transition: WAITING → CALLED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Queue called successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status transition"),
        @ApiResponse(responseCode = "404", description = "Queue not found")
    })
    @PreAuthorize("hasAnyRole('NURSE', 'RECEPTIONIST')")
    @PostMapping("/{id}/call")
    public ResponseEntity<QueueResponse> callQueue(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue ID", required = true)
        @PathVariable UUID id
    ) {
        QueueResponse response = queueService.callQueue(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Start serving queue",
        description = "Start serving patient. Status transition: CALLED → SERVING. Also updates appointment status to IN_PROGRESS."
    )
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{id}/serve")
    public ResponseEntity<QueueResponse> startServing(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue ID", required = true)
        @PathVariable UUID id
    ) {
        QueueResponse response = queueService.startServing(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Complete queue",
        description = "Complete queue service. Status transition: SERVING → COMPLETED. Also updates appointment status to COMPLETED."
    )
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{id}/complete")
    public ResponseEntity<QueueResponse> completeQueue(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue ID", required = true)
        @PathVariable UUID id
    ) {
        QueueResponse response = queueService.completeQueue(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Skip queue",
        description = "Skip patient's turn. Can skip WAITING or CALLED queues."
    )
    @PreAuthorize("hasAnyRole('NURSE', 'RECEPTIONIST')")
    @PostMapping("/{id}/skip")
    public ResponseEntity<QueueResponse> skipQueue(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue ID", required = true)
        @PathVariable UUID id
    ) {
        QueueResponse response = queueService.skipQueue(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update queue notes")
    @PreAuthorize("hasAnyRole('NURSE', 'RECEPTIONIST')")
    @PatchMapping("/{id}/notes")
    public ResponseEntity<QueueResponse> updateQueueNotes(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Queue ID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateQueueNotesRequest request
    ) {
        QueueResponse response = queueService.updateQueueNotes(clinicId, id, request);
        return ResponseEntity.ok(response);
    }
}
