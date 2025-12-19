package com.hustle.clinic.modules.appointment.controller;

import com.hustle.clinic.modules.appointment.dto.*;
import com.hustle.clinic.modules.appointment.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for Appointment operations
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Appointment management endpoints")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @Operation(
        summary = "Create a new appointment",
        description = "Creates a new appointment with validation for time conflicts and resource availability"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Appointment created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input or time conflict"),
        @ApiResponse(responseCode = "404", description = "Patient, doctor, or room not found")
    })
    @PreAuthorize("hasRole('RECEPTIONIST')")
    @PostMapping
    public ResponseEntity<AppointmentResponse> createAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Valid @RequestBody CreateAppointmentRequest request
    ) {
        AppointmentResponse response = appointmentService.createAppointment(clinicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get appointment by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Appointment found"),
        @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id
    ) {
        AppointmentResponse response = appointmentService.getAppointmentById(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get all appointments",
        description = "Get all appointments for a clinic with pagination"
    )
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<Page<AppointmentResponse>> getAllAppointments(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PageableDefault(size = 20, sort = "appointmentDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<AppointmentResponse> response = appointmentService.getAllAppointments(clinicId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get appointments by patient")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<Page<AppointmentResponse>> getAppointmentsByPatient(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Patient ID", required = true)
        @PathVariable UUID patientId,
        @PageableDefault(size = 20, sort = "appointmentDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<AppointmentResponse> response = appointmentService.getAppointmentsByPatient(clinicId, patientId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get appointments by doctor")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<Page<AppointmentResponse>> getAppointmentsByDoctor(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Doctor ID", required = true)
        @PathVariable UUID doctorId,
        @PageableDefault(size = 20, sort = "appointmentDate", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<AppointmentResponse> response = appointmentService.getAppointmentsByDoctor(clinicId, doctorId, pageable);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get appointments by date")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/date/{date}")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsByDate(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment date (YYYY-MM-DD)", required = true)
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<AppointmentResponse> response = appointmentService.getAppointmentsByDate(clinicId, date);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Update appointment",
        description = "Update appointment details. Only BOOKED appointments can be updated."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Appointment updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input or time conflict"),
        @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    @PreAuthorize("hasRole('RECEPTIONIST')")
    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponse> updateAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateAppointmentRequest request
    ) {
        AppointmentResponse response = appointmentService.updateAppointment(clinicId, id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Check in appointment",
        description = "Check in patient for appointment. Status transition: BOOKED → CHECKED_IN. Automatically creates queue entry."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Appointment checked in successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status transition"),
        @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    @PreAuthorize("hasRole('RECEPTIONIST')")
    @PostMapping("/{id}/check-in")
    public ResponseEntity<AppointmentResponse> checkInAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id
    ) {
        AppointmentResponse response = appointmentService.checkInAppointment(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Start appointment",
        description = "Start appointment. Status transition: CHECKED_IN → IN_PROGRESS"
    )
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{id}/start")
    public ResponseEntity<AppointmentResponse> startAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id
    ) {
        AppointmentResponse response = appointmentService.startAppointment(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Complete appointment",
        description = "Complete appointment. Status transition: IN_PROGRESS → COMPLETED"
    )
    @PreAuthorize("hasRole('DOCTOR')")
    @PostMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id
    ) {
        AppointmentResponse response = appointmentService.completeAppointment(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Cancel appointment",
        description = "Cancel appointment. Can only cancel BOOKED or CHECKED_IN appointments."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Appointment cancelled successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status transition"),
        @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    @PreAuthorize("hasRole('RECEPTIONIST')")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody CancelAppointmentRequest request
    ) {
        AppointmentResponse response = appointmentService.cancelAppointment(clinicId, id, request);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Delete appointment",
        description = "Soft delete appointment"
    )
    @PreAuthorize("hasRole('RECEPTIONIST')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Appointment ID", required = true)
        @PathVariable UUID id
    ) {
        appointmentService.deleteAppointment(clinicId, id);
        return ResponseEntity.noContent().build();
    }
}
