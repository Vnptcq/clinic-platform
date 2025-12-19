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
import org.springframework.web.bind.annotation.RestController;

import com.hustle.clinic.modules.billing.dto.CancelPaymentRequest;
import com.hustle.clinic.modules.billing.dto.CompletePaymentRequest;
import com.hustle.clinic.modules.billing.dto.CreatePaymentRequest;
import com.hustle.clinic.modules.billing.dto.FailPaymentRequest;
import com.hustle.clinic.modules.billing.dto.InvoicePaymentStatusResponse;
import com.hustle.clinic.modules.billing.dto.PaymentResponse;
import com.hustle.clinic.modules.billing.dto.PaymentSummaryResponse;
import com.hustle.clinic.modules.billing.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for Payment Management - Phase 5.2 Payment Core
 * 
 * WORKFLOW:
 * 1. Create payment for ISSUED invoice (PENDING status)
 * 2. Complete payment (PENDING → COMPLETED, affects invoice balance)
 * 3. Fail payment if processing failed (PENDING → FAILED)
 * 4. Cancel payment if needed (PENDING → CANCELLED)
 * 
 * CRITICAL business rules:
 * - Only ISSUED invoices can accept payments
 * - Payment amount must be > 0 and <= remaining balance
 * - Only COMPLETED payments affect invoice balance
 * - COMPLETED payments are IMMUTABLE
 * - Invoice auto-transitions to PAID when fully settled
 * 
 * Headers:
 * - X-Clinic-ID: Clinic UUID (REQUIRED)
 * - X-User-ID: User UUID (REQUIRED for create payment - receivedBy)
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Create payment for invoice
     * 
     * POST /api/v1/payments/invoices/{invoiceId}
     * 
     * Creates new payment with PENDING status.
     * Validates:
     * - Invoice is ISSUED
     * - Amount > 0
     * - Amount <= remaining balance (prevents overpayment)
     * 
     * Headers:
     * - X-Clinic-ID: Clinic UUID
     * - X-User-ID: User UUID (staff receiving payment)
     * 
     * @param clinicId - Clinic ID from header
     * @param userId - User ID from header (receivedBy)
     * @param invoiceId - Invoice to pay
     * @param request - Payment details (amount, method, notes)
     * @return PaymentResponse with PENDING status
     */
    @PostMapping("/invoices/{invoiceId}")
    public ResponseEntity<PaymentResponse> createPayment(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @RequestHeader("X-User-ID") UUID userId,
        @PathVariable UUID invoiceId,
        @Valid @RequestBody CreatePaymentRequest request
    ) {
        log.info("Create payment request for invoice {} by user {} in clinic {}", 
            invoiceId, userId, clinicId);

        // Validate invoiceId matches request
        if (!invoiceId.equals(request.invoiceId())) {
            throw new IllegalArgumentException("Invoice ID in path does not match request body");
        }

        PaymentResponse response = paymentService.createPayment(clinicId, userId, request);

        log.info("Created payment {} with reference {} for invoice {}", 
            response.id(), response.paymentReference(), invoiceId);

        return ResponseEntity.ok(response);
    }

    /**
     * Complete payment
     * 
     * POST /api/v1/payments/{paymentId}/complete
     * 
     * Transitions PENDING → COMPLETED.
     * - Sets paid_at timestamp
     * - Payment becomes IMMUTABLE
     * - Updates invoice balance
     * - May update invoice status to PAID if fully settled
     * 
     * @param clinicId - Clinic ID from header
     * @param paymentId - Payment to complete
     * @param request - Optional paid_at timestamp (default NOW)
     * @return PaymentResponse with COMPLETED status
     */
    @PostMapping("/{paymentId}/complete")
    public ResponseEntity<PaymentResponse> completePayment(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @PathVariable UUID paymentId,
        @RequestBody(required = false) CompletePaymentRequest request
    ) {
        log.info("Complete payment request for payment {} in clinic {}", paymentId, clinicId);

        CompletePaymentRequest req = request != null ? request : new CompletePaymentRequest(null);
        PaymentResponse response = paymentService.completePayment(clinicId, paymentId, req);

        log.info("Completed payment {} (amount: {})", paymentId, response.amount());

        return ResponseEntity.ok(response);
    }

    /**
     * Fail payment
     * 
     * POST /api/v1/payments/{paymentId}/fail
     * 
     * Transitions PENDING → FAILED.
     * - Sets failure_reason (REQUIRED)
     * - Does NOT affect invoice balance
     * - Payment becomes FINAL (immutable)
     * 
     * @param clinicId - Clinic ID from header
     * @param paymentId - Payment to fail
     * @param request - Failure reason (REQUIRED)
     * @return PaymentResponse with FAILED status
     */
    @PostMapping("/{paymentId}/fail")
    public ResponseEntity<PaymentResponse> failPayment(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @PathVariable UUID paymentId,
        @Valid @RequestBody FailPaymentRequest request
    ) {
        log.info("Fail payment request for payment {} in clinic {}: {}", 
            paymentId, clinicId, request.failureReason());

        PaymentResponse response = paymentService.failPayment(clinicId, paymentId, request);

        log.info("Failed payment {}: {}", paymentId, request.failureReason());

        return ResponseEntity.ok(response);
    }

    /**
     * Cancel payment
     * 
     * POST /api/v1/payments/{paymentId}/cancel
     * 
     * Transitions PENDING → CANCELLED.
     * - Sets cancellation reason (REQUIRED)
     * - Does NOT affect invoice balance
     * - Payment becomes FINAL (immutable)
     * 
     * @param clinicId - Clinic ID from header
     * @param paymentId - Payment to cancel
     * @param request - Cancellation reason (REQUIRED)
     * @return PaymentResponse with CANCELLED status
     */
    @PostMapping("/{paymentId}/cancel")
    public ResponseEntity<PaymentResponse> cancelPayment(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @PathVariable UUID paymentId,
        @Valid @RequestBody CancelPaymentRequest request
    ) {
        log.info("Cancel payment request for payment {} in clinic {}: {}", 
            paymentId, clinicId, request.reason());

        PaymentResponse response = paymentService.cancelPayment(clinicId, paymentId, request);

        log.info("Cancelled payment {}: {}", paymentId, request.reason());

        return ResponseEntity.ok(response);
    }

    /**
     * Get payment by ID
     * 
     * GET /api/v1/payments/{paymentId}
     * 
     * @param clinicId - Clinic ID from header
     * @param paymentId - Payment ID
     * @return PaymentResponse with full payment details
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @PathVariable UUID paymentId
    ) {
        log.info("Get payment request for payment {} in clinic {}", paymentId, clinicId);

        PaymentResponse response = paymentService.getPayment(clinicId, paymentId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all payments for invoice
     * 
     * GET /api/v1/payments/invoices/{invoiceId}
     * 
     * Returns all payments (PENDING, COMPLETED, FAILED, CANCELLED)
     * Ordered by creation date descending.
     * 
     * Use for:
     * - Payment history
     * - Audit trail
     * - Payment list UI
     * 
     * @param clinicId - Clinic ID from header
     * @param invoiceId - Invoice ID
     * @return List of PaymentSummaryResponse
     */
    @GetMapping("/invoices/{invoiceId}")
    public ResponseEntity<List<PaymentSummaryResponse>> getInvoicePayments(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @PathVariable UUID invoiceId
    ) {
        log.info("Get payments for invoice {} in clinic {}", invoiceId, clinicId);

        List<PaymentSummaryResponse> responses = paymentService.getInvoicePayments(clinicId, invoiceId);

        log.info("Found {} payments for invoice {}", responses.size(), invoiceId);

        return ResponseEntity.ok(responses);
    }

    /**
     * Get invoice payment status
     * 
     * GET /api/v1/payments/invoices/{invoiceId}/status
     * 
     * CRITICAL endpoint for payment workflow.
     * Returns:
     * - invoiceTotal (source of truth)
     * - totalPaid (SUM of COMPLETED payments)
     * - remainingBalance (invoiceTotal - totalPaid)
     * - invoiceStatus (ISSUED or PAID)
     * 
     * Use for:
     * - Display remaining balance before creating payment
     * - Validate payment amount in UI
     * - Show payment progress
     * 
     * @param clinicId - Clinic ID from header
     * @param invoiceId - Invoice ID
     * @return InvoicePaymentStatusResponse
     */
    @GetMapping("/invoices/{invoiceId}/status")
    public ResponseEntity<InvoicePaymentStatusResponse> getInvoicePaymentStatus(
        @RequestHeader("X-Clinic-ID") UUID clinicId,
        @PathVariable UUID invoiceId
    ) {
        log.info("Get payment status for invoice {} in clinic {}", invoiceId, clinicId);

        InvoicePaymentStatusResponse response = paymentService.getInvoicePaymentStatus(clinicId, invoiceId);

        log.info("Invoice {} status: total={}, paid={}, remaining={}, status={}", 
            invoiceId, 
            response.invoiceTotal(), 
            response.totalPaid(), 
            response.remainingBalance(), 
            response.invoiceStatus());

        return ResponseEntity.ok(response);
    }
}
