package com.hustle.clinic.modules.billing.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hustle.clinic.modules.billing.dto.CancelInvoiceRequest;
import com.hustle.clinic.modules.billing.dto.CreateInvoiceRequest;
import com.hustle.clinic.modules.billing.dto.InvoiceResponse;
import com.hustle.clinic.modules.billing.dto.InvoiceSummaryResponse;
import com.hustle.clinic.modules.billing.dto.IssueInvoiceRequest;
import com.hustle.clinic.modules.billing.enums.InvoiceStatus;
import com.hustle.clinic.modules.billing.service.InvoiceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for Invoice Management - Phase 5.1 Billing Core
 * 
 * WORKFLOW:
 * 1. Create invoice from COMPLETED appointment (DRAFT status)
 * 2. Review invoice and items
 * 3. Issue invoice (DRAFT → ISSUED, IMMUTABLE)
 * 4. Cancel invoice if needed (before PAID)
 * 
 * NOTE: Payment handling is Phase 5.2
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    /**
     * Create invoice for appointment
     * 
     * Status: DRAFT
     * 
     * Requirements:
     * - Appointment must be COMPLETED
     * - Medical record must be finalized
     * - No existing invoice for appointment
     * - Medical record must have services or prescriptions
     * 
     * POST /api/v1/invoices
     */
    @PostMapping
    public ResponseEntity<InvoiceResponse> createInvoice(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @Valid @RequestBody CreateInvoiceRequest request) {
        
        log.info("POST /api/v1/invoices - Creating invoice for appointment: {}",
            request.appointmentId());

        InvoiceResponse response = invoiceService.createInvoice(clinicId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get invoice by ID
     * 
     * Returns full invoice with all items
     * 
     * GET /api/v1/invoices/{invoiceId}
     */
    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID invoiceId) {
        
        log.debug("GET /api/v1/invoices/{}", invoiceId);

        InvoiceResponse response = invoiceService.getInvoiceById(clinicId, invoiceId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get invoice by appointment ID
     * 
     * Returns full invoice with all items, or 404 if not found
     * 
     * GET /api/v1/invoices?appointmentId={appointmentId}
     */
    @GetMapping(params = "appointmentId")
    public ResponseEntity<InvoiceResponse> getInvoiceByAppointment(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestParam UUID appointmentId) {
        
        log.debug("GET /api/v1/invoices?appointmentId={}", appointmentId);

        InvoiceResponse response = invoiceService.getInvoiceByAppointmentId(
            clinicId, appointmentId);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get all invoices for patient
     * 
     * Returns summary list (without items for performance)
     * 
     * GET /api/v1/invoices?patientId={patientId}
     */
    @GetMapping(params = "patientId")
    public ResponseEntity<List<InvoiceSummaryResponse>> getPatientInvoices(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestParam UUID patientId) {
        
        log.debug("GET /api/v1/invoices?patientId={}", patientId);

        List<InvoiceSummaryResponse> responses = invoiceService.getPatientInvoices(
            clinicId, patientId);

        return ResponseEntity.ok(responses);
    }

    /**
     * Get invoices by status
     * 
     * Returns summary list (without items for performance)
     * 
     * GET /api/v1/invoices?status={status}
     */
    @GetMapping(params = "status")
    public ResponseEntity<List<InvoiceSummaryResponse>> getInvoicesByStatus(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestParam InvoiceStatus status) {
        
        log.debug("GET /api/v1/invoices?status={}", status);

        List<InvoiceSummaryResponse> responses = invoiceService.getInvoicesByStatus(
            clinicId, status);

        return ResponseEntity.ok(responses);
    }

    /**
     * Issue invoice (DRAFT → ISSUED)
     * 
     * Requirements:
     * - Invoice must be DRAFT
     * - Invoice must have items
     * 
     * Actions:
     * - Generates invoice_number
     * - Sets issued_at timestamp
     * - Sets issued_by from request header
     * - Transitions to ISSUED status
     * - Invoice becomes IMMUTABLE
     * 
     * POST /api/v1/invoices/{invoiceId}/issue
     */
    @PostMapping("/{invoiceId}/issue")
    public ResponseEntity<InvoiceResponse> issueInvoice(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @RequestHeader("X-User-ID") UUID issuedBy, // TODO: Get from JWT when auth is implemented
            @PathVariable UUID invoiceId,
            @Valid @RequestBody(required = false) IssueInvoiceRequest request) {
        
        log.info("POST /api/v1/invoices/{}/issue - Issuing invoice, issuedBy: {}",
            invoiceId, issuedBy);

        InvoiceResponse response = invoiceService.issueInvoice(
            clinicId, invoiceId, issuedBy,
            request != null ? request : new IssueInvoiceRequest());

        return ResponseEntity.ok(response);
    }

    /**
     * Cancel invoice
     * 
     * Requirements:
     * - Invoice must NOT be PAID
     * - Cancellation reason is REQUIRED
     * 
     * Actions:
     * - Sets cancelled_reason
     * - Transitions to CANCELLED status
     * - Invoice becomes IMMUTABLE
     * 
     * POST /api/v1/invoices/{invoiceId}/cancel
     */
    @PostMapping("/{invoiceId}/cancel")
    public ResponseEntity<InvoiceResponse> cancelInvoice(
            @RequestHeader("X-Clinic-ID") UUID clinicId,
            @PathVariable UUID invoiceId,
            @Valid @RequestBody CancelInvoiceRequest request) {
        
        log.info("POST /api/v1/invoices/{}/cancel - Cancelling invoice, reason: {}",
            invoiceId, request.reason());

        InvoiceResponse response = invoiceService.cancelInvoice(
            clinicId, invoiceId, request);

        return ResponseEntity.ok(response);
    }
}
