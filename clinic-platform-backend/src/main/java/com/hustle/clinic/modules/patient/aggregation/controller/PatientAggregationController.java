package com.hustle.clinic.modules.patient.aggregation.controller;

import com.hustle.clinic.modules.patient.aggregation.dto.PatientActiveCareResponse;
import com.hustle.clinic.modules.patient.aggregation.dto.PatientMedicalSummaryResponse;
import com.hustle.clinic.modules.patient.aggregation.dto.PatientTimelineResponse;
import com.hustle.clinic.modules.patient.aggregation.dto.VisitSummaryResponse;
import com.hustle.clinic.modules.patient.aggregation.service.PatientAggregationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Patient Aggregation Controller
 * Phase 7.2: Patient-Centric API Layer
 * 
 * PURPOSE: Provide read-only aggregation APIs for patient data
 * - Patient Timeline (all events chronologically)
 * - Medical Summary (clinical overview)
 * - Active Care (ongoing treatment)
 * - Visit Summary (appointment-based)
 * 
 * SECURITY: All endpoints require authentication
 * Role-based data filtering applied in service layer
 */
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Patient Aggregation", description = "Patient-centric data aggregation APIs - read-only comprehensive patient views")
@SecurityRequirement(name = "Bearer Authentication")
public class PatientAggregationController {

    private final PatientAggregationService patientAggregationService;

    /**
     * Get complete patient timeline with all events
     * 
     * Data sources: Appointments, Medical Records, Lab Orders, Lab Results, Prescriptions, Invoices, Payments
     * 
     * Authorization:
     * - DOCTOR, NURSE: full clinical data
     * - PATIENT (via UserPatient): read-only, no billing
     * - CASHIER: billing data only
     * - Others: FORBIDDEN
     * 
     * @param clinicId Clinic ID from path
     * @param patientId Patient ID
     * @return Complete timeline sorted by date DESC
     */
    @Operation(
        summary = "Get patient complete timeline",
        description = "Retrieves all patient events (appointments, medical records, lab orders/results, prescriptions, invoices, payments) in chronological order. Role-based filtering applies."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Timeline retrieved successfully",
            content = @Content(schema = @Schema(implementation = PatientTimelineResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions"),
        @ApiResponse(responseCode = "404", description = "Patient not found")
    })
    @GetMapping("/{patientId}/timeline")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PatientTimelineResponse> getPatientTimeline(
            @Parameter(description = "Clinic ID", required = true) @RequestHeader("X-Clinic-Id") UUID clinicId,
            @Parameter(description = "Patient ID", required = true) @PathVariable UUID patientId) {
        
        log.info("GET /api/v1/patients/{}/timeline - clinicId: {}", patientId, clinicId);
        
        PatientTimelineResponse response = patientAggregationService.getPatientTimeline(clinicId, patientId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get patient medical summary
     * 
     * Fast overview for doctor before consultation
     * Excludes billing information - clinical data only
     * 
     * Authorization: Authenticated users only
     * 
     * @param clinicId Clinic ID from header
     * @param patientId Patient ID
     * @return Medical summary with chronic diseases, allergies, last visit, active prescriptions count
     */
    @Operation(
        summary = "Get patient medical summary",
        description = "Fast clinical overview for doctors before consultation. Includes chronic diseases, allergies, last visit info, and active prescription count. No billing data."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Medical summary retrieved successfully",
            content = @Content(schema = @Schema(implementation = PatientMedicalSummaryResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "Patient not found")
    })
    @GetMapping("/{patientId}/medical-summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PatientMedicalSummaryResponse> getPatientMedicalSummary(
            @Parameter(description = "Clinic ID", required = true) @RequestHeader("X-Clinic-Id") UUID clinicId,
            @Parameter(description = "Patient ID", required = true) @PathVariable UUID patientId) {
        
        log.info("GET /api/v1/patients/{}/medical-summary - clinicId: {}", patientId, clinicId);
        
        PatientMedicalSummaryResponse response = patientAggregationService.getPatientMedicalSummary(clinicId, patientId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get active care view
     * 
     * Shows what's currently ongoing:
     * - Active prescriptions (ISSUED, PARTIALLY_DISPENSED)
     * - Pending lab orders (ORDERED, SAMPLE_COLLECTED, PROCESSING)
     * - Upcoming appointments (SCHEDULED, CHECKED_IN)
     * 
     * Authorization: Authenticated users only
     * 
     * @param clinicId Clinic ID from header
     * @param patientId Patient ID
     * @return Active care items sorted by urgency
     */
    @Operation(
        summary = "Get active care items",
        description = "Shows currently ongoing treatment items: active prescriptions, pending lab orders, and upcoming appointments. Sorted by urgency."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Active care items retrieved successfully",
            content = @Content(schema = @Schema(implementation = PatientActiveCareResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "Patient not found")
    })
    @GetMapping("/{patientId}/active-care")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PatientActiveCareResponse> getPatientActiveCare(
            @Parameter(description = "Clinic ID", required = true) @RequestHeader("X-Clinic-Id") UUID clinicId,
            @Parameter(description = "Patient ID", required = true) @PathVariable UUID patientId) {
        
        log.info("GET /api/v1/patients/{}/active-care - clinicId: {}", patientId, clinicId);
        
        PatientActiveCareResponse response = patientAggregationService.getPatientActiveCare(clinicId, patientId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get visit summary for an appointment
     * 
     * Temporary solution until Visit entity is created in Phase 7.3
     * Aggregates all data related to a single appointment visit:
     * - Appointment info
     * - Medical record
     * - Lab orders
     * - Prescriptions
     * - Invoice and payments
     * 
     * Authorization:
     * - DOCTOR: full access
     * - NURSE: no billing
     * - PATIENT: read-only
     * - CASHIER: billing only
     * 
     * @param clinicId Clinic ID from header
     * @param appointmentId Appointment ID
     * @return Complete visit summary
     */
    @Operation(
        summary = "Get visit summary",
        description = "Aggregates all data related to a single appointment visit: appointment info, medical record, lab orders, prescriptions, invoice and payments. Role-based filtering applies."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Visit summary retrieved successfully",
            content = @Content(schema = @Schema(implementation = VisitSummaryResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    @GetMapping("/appointments/{appointmentId}/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<VisitSummaryResponse> getVisitSummary(
            @Parameter(description = "Clinic ID", required = true) @RequestHeader("X-Clinic-Id") UUID clinicId,
            @Parameter(description = "Appointment ID", required = true) @PathVariable UUID appointmentId) {
        
        log.info("GET /api/v1/patients/appointments/{}/summary - clinicId: {}", appointmentId, clinicId);
        
        VisitSummaryResponse response = patientAggregationService.getVisitSummary(clinicId, appointmentId);
        return ResponseEntity.ok(response);
    }
}
