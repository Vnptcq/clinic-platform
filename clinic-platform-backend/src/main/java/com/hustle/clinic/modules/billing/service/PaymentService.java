package com.hustle.clinic.modules.billing.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.modules.billing.dto.CancelPaymentRequest;
import com.hustle.clinic.modules.billing.dto.CompletePaymentRequest;
import com.hustle.clinic.modules.billing.dto.CreatePaymentRequest;
import com.hustle.clinic.modules.billing.dto.FailPaymentRequest;
import com.hustle.clinic.modules.billing.dto.InvoicePaymentStatusResponse;
import com.hustle.clinic.modules.billing.dto.PaymentResponse;
import com.hustle.clinic.modules.billing.dto.PaymentSummaryResponse;
import com.hustle.clinic.modules.billing.entity.Invoice;
import com.hustle.clinic.modules.billing.entity.Payment;
import com.hustle.clinic.modules.billing.enums.InvoiceStatus;
import com.hustle.clinic.modules.billing.enums.PaymentStatus;
import com.hustle.clinic.modules.billing.exception.InvalidPaymentAmountException;
import com.hustle.clinic.modules.billing.exception.InvoiceAlreadyPaidException;
import com.hustle.clinic.modules.billing.exception.InvoiceNotFoundException;
import com.hustle.clinic.modules.billing.exception.InvoiceNotPayableException;
import com.hustle.clinic.modules.billing.exception.PaymentAlreadyFinalException;
import com.hustle.clinic.modules.billing.exception.PaymentNotFoundException;
import com.hustle.clinic.modules.billing.mapper.PaymentMapper;
import com.hustle.clinic.modules.billing.repository.InvoiceRepository;
import com.hustle.clinic.modules.billing.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for Payment management
 * 
 * CRITICAL business rules:
 * 1. Only COMPLETED payments affect invoice balance
 * 2. Payment amount MUST be > 0 and <= remaining balance
 * 3. Overpayment is STRICTLY FORBIDDEN
 * 4. COMPLETED payments are FINANCIALLY IMMUTABLE
 * 5. Auto-update Invoice status to PAID when fully settled
 * 6. Multiple payments per invoice (partial payment support)
 * 
 * Workflow:
 * - createPayment(): Creates PENDING payment, validates amount <= remaining balance
 * - completePayment(): PENDING → COMPLETED, updates invoice status if fully paid
 * - failPayment(): PENDING → FAILED, does NOT affect invoice balance
 * - cancelPayment(): PENDING → CANCELLED, does NOT affect invoice balance
 * 
 * Integration:
 * - Calls InvoiceService.updateInvoiceStatusToPaid() when payment completes invoice
 * - Does NOT modify invoice amounts directly
 * - Invoice total is SOURCE OF TRUTH
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentMapper paymentMapper;
    private final InvoiceService invoiceService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Create new payment (PENDING status)
     * 
     * Workflow:
     * 1. Validate invoice exists and is ISSUED
     * 2. Validate amount > 0
     * 3. Calculate remaining balance = invoice.total - SUM(COMPLETED payments)
     * 4. Validate amount <= remaining balance (prevent overpayment)
     * 5. Generate unique payment_reference (PAY-YYYYMMDD-NNNNN)
     * 6. Create payment with status = PENDING
     * 
     * @throws InvoiceNotFoundException if invoice not found
     * @throws InvoiceNotPayableException if invoice is not ISSUED
     * @throws InvoiceAlreadyPaidException if invoice already fully paid
     * @throws InvalidPaymentAmountException if amount invalid or exceeds balance
     */
    @Transactional
    public PaymentResponse createPayment(UUID clinicId, UUID receivedBy, CreatePaymentRequest request) {
        log.info("Creating payment for invoice {} in clinic {} by user {}", 
            request.invoiceId(), clinicId, receivedBy);

        // 1. Validate invoice exists and belongs to clinic
        Invoice invoice = invoiceRepository.findByIdAndClinicId(request.invoiceId(), clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + request.invoiceId()));

        // 2. Validate invoice is ISSUED (only ISSUED invoices can accept payments)
        if (invoice.getStatus() != InvoiceStatus.ISSUED) {
            throw new InvoiceNotPayableException(invoice.getId(), invoice.getStatus());
        }

        // 3. Validate amount > 0
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw InvalidPaymentAmountException.zeroOrNegative(request.amount());
        }

        // 4. Calculate remaining balance (CRITICAL: only COMPLETED payments count)
        BigDecimal totalPaid = paymentRepository.sumCompletedPaymentsByInvoiceId(invoice.getId());
        BigDecimal remainingBalance = invoice.getTotalAmount().subtract(totalPaid);

        // 5. Check if invoice already fully paid
        if (remainingBalance.compareTo(BigDecimal.ZERO) == 0) {
            throw new InvoiceAlreadyPaidException(invoice.getId());
        }

        // 6. Validate amount does not exceed remaining balance (prevent overpayment)
        if (request.amount().compareTo(remainingBalance) > 0) {
            throw InvalidPaymentAmountException.exceedsBalance(
                invoice.getId(),
                request.amount(),
                remainingBalance
            );
        }

        // 7. Generate unique payment reference
        String paymentReference = generatePaymentReference();

        // 8. Create payment entity (status = PENDING)
        Payment payment = Payment.builder()
            .clinicId(clinicId)
            .invoiceId(invoice.getId())
            .paymentReference(paymentReference)
            .method(request.method())
            .status(PaymentStatus.PENDING)
            .amount(request.amount())
            .receivedBy(receivedBy)
            .notes(request.notes())
            .build();

        payment = paymentRepository.save(payment);

        log.info("Created payment {} with reference {} for invoice {} (amount: {}, remaining: {})",
            payment.getId(), paymentReference, invoice.getId(), request.amount(), remainingBalance);

        return paymentMapper.toResponse(payment);
    }

    /**
     * Complete payment (PENDING → COMPLETED)
     * 
     * CRITICAL workflow:
     * 1. Validate payment exists and is PENDING
     * 2. Set status = COMPLETED, paid_at timestamp
     * 3. Calculate new totalPaid = SUM(COMPLETED payments) INCLUDING this one
     * 4. If totalPaid == invoice.total: Call InvoiceService.updateInvoiceStatusToPaid()
     * 5. Payment becomes IMMUTABLE
     * 
     * @throws PaymentNotFoundException if payment not found
     * @throws PaymentAlreadyFinalException if payment not PENDING
     */
    @Transactional
    public PaymentResponse completePayment(UUID clinicId, UUID paymentId, CompletePaymentRequest request) {
        log.info("Completing payment {} in clinic {}", paymentId, clinicId);

        // 1. Find payment
        Payment payment = paymentRepository.findByIdAndClinicId(paymentId, clinicId)
            .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        // 2. Validate payment is PENDING
        if (!payment.isPending()) {
            throw new PaymentAlreadyFinalException(paymentId, payment.getStatus(), PaymentStatus.COMPLETED);
        }

        // 3. Update payment to COMPLETED
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(request.getPaidAtOrNow());
        payment.setUpdatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        log.info("Payment {} completed successfully (amount: {})", paymentId, savedPayment.getAmount());

        // 4. CRITICAL: Calculate total paid INCLUDING this payment
        BigDecimal totalPaid = paymentRepository.sumCompletedPaymentsByInvoiceId(savedPayment.getInvoiceId());

        // 5. Get invoice to check if fully paid
        UUID invoiceIdForLookup = savedPayment.getInvoiceId();
        Invoice invoice = invoiceRepository.findById(invoiceIdForLookup)
            .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceIdForLookup));

        // 6. If invoice fully paid, update status to PAID
        if (totalPaid.compareTo(invoice.getTotalAmount()) == 0) {
            log.info("Invoice {} fully paid (total: {}, paid: {}). Updating status to PAID.",
                invoice.getId(), invoice.getTotalAmount(), totalPaid);

            invoiceService.updateInvoiceStatusToPaid(clinicId, invoice.getId());
        } else {
            log.info("Invoice {} partially paid (total: {}, paid: {}, remaining: {})",
                invoice.getId(), invoice.getTotalAmount(), totalPaid, invoice.getTotalAmount().subtract(totalPaid));
        }

        return paymentMapper.toResponse(savedPayment);
    }

    /**
     * Fail payment (PENDING → FAILED)
     * 
     * Workflow:
     * 1. Validate payment is PENDING
     * 2. Set status = FAILED, failure_reason
     * 3. Does NOT affect invoice balance
     * 4. Payment becomes FINAL (immutable)
     * 
     * @throws PaymentNotFoundException if payment not found
     * @throws PaymentAlreadyFinalException if payment not PENDING
     */
    @Transactional
    public PaymentResponse failPayment(UUID clinicId, UUID paymentId, FailPaymentRequest request) {
        log.info("Failing payment {} in clinic {}: {}", paymentId, clinicId, request.failureReason());

        // 1. Find payment
        Payment payment = paymentRepository.findByIdAndClinicId(paymentId, clinicId)
            .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        // 2. Validate payment is PENDING
        if (!payment.isPending()) {
            throw new PaymentAlreadyFinalException(paymentId, payment.getStatus(), PaymentStatus.FAILED);
        }

        // 3. Update payment to FAILED
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(request.failureReason());
        payment.setUpdatedAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        log.info("Payment {} marked as FAILED: {}", paymentId, request.failureReason());

        return paymentMapper.toResponse(payment);
    }

    /**
     * Cancel payment (PENDING → CANCELLED)
     * 
     * Workflow:
     * 1. Validate payment is PENDING
     * 2. Set status = CANCELLED, append reason to notes
     * 3. Does NOT affect invoice balance
     * 4. Payment becomes FINAL (immutable)
     * 
     * @throws PaymentNotFoundException if payment not found
     * @throws PaymentAlreadyFinalException if payment not PENDING
     */
    @Transactional
    public PaymentResponse cancelPayment(UUID clinicId, UUID paymentId, CancelPaymentRequest request) {
        log.info("Cancelling payment {} in clinic {}: {}", paymentId, clinicId, request.reason());

        // 1. Find payment
        Payment payment = paymentRepository.findByIdAndClinicId(paymentId, clinicId)
            .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        // 2. Validate payment is PENDING
        if (!payment.isPending()) {
            throw new PaymentAlreadyFinalException(paymentId, payment.getStatus(), PaymentStatus.CANCELLED);
        }

        // 3. Update payment to CANCELLED
        payment.setStatus(PaymentStatus.CANCELLED);
        
        // Append cancellation reason to notes
        String cancellationNote = "CANCELLED: " + request.reason();
        String existingNotes = payment.getNotes();
        payment.setNotes(existingNotes == null ? cancellationNote : existingNotes + "\n" + cancellationNote);
        
        payment.setUpdatedAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        log.info("Payment {} cancelled: {}", paymentId, request.reason());

        return paymentMapper.toResponse(payment);
    }

    /**
     * Get payment by ID
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(UUID clinicId, UUID paymentId) {
        Payment payment = paymentRepository.findByIdAndClinicId(paymentId, clinicId)
            .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        return paymentMapper.toResponse(payment);
    }

    /**
     * Get all payments for invoice
     * Returns all payments (PENDING, COMPLETED, FAILED, CANCELLED)
     * Ordered by creation date descending
     */
    @Transactional(readOnly = true)
    public List<PaymentSummaryResponse> getInvoicePayments(UUID clinicId, UUID invoiceId) {
        // Validate invoice exists
        invoiceRepository.findByIdAndClinicId(invoiceId, clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        List<Payment> payments = paymentRepository.findAllByInvoiceIdOrderByCreatedAtDesc(invoiceId);

        return payments.stream()
            .map(paymentMapper::toSummaryResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get invoice payment status summary
     * 
     * CRITICAL: Returns:
     * - invoiceTotal (source of truth)
     * - totalPaid (SUM of COMPLETED payments only)
     * - remainingBalance (invoiceTotal - totalPaid)
     * - invoiceStatus (ISSUED or PAID)
     * 
     * Used by UI to:
     * - Display payment progress
     * - Validate payment amount before creation
     * - Show remaining balance
     */
    @Transactional(readOnly = true)
    public InvoicePaymentStatusResponse getInvoicePaymentStatus(UUID clinicId, UUID invoiceId) {
        // 1. Get invoice
        Invoice invoice = invoiceRepository.findByIdAndClinicId(invoiceId, clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // 2. Calculate total paid (COMPLETED payments only)
        BigDecimal totalPaid = paymentRepository.sumCompletedPaymentsByInvoiceId(invoiceId);

        // 3. Calculate remaining balance
        BigDecimal remainingBalance = invoice.getTotalAmount().subtract(totalPaid);

        log.debug("Invoice {} payment status: total={}, paid={}, remaining={}, status={}",
            invoiceId, invoice.getTotalAmount(), totalPaid, remainingBalance, invoice.getStatus());

        return new InvoicePaymentStatusResponse(
            invoice.getId(),
            invoice.getTotalAmount(),
            totalPaid,
            remainingBalance,
            invoice.getStatus()
        );
    }

    /**
     * Generate unique payment reference
     * Format: PAY-YYYYMMDD-NNNNN
     * 
     * Example: PAY-20240115-00001
     */
    private String generatePaymentReference() {
        LocalDate today = LocalDate.now();
        String datePrefix = today.format(DATE_FORMATTER);

        // Get max sequence for today
        int maxSequence = paymentRepository.getMaxSequenceForDate(datePrefix);
        int nextSequence = maxSequence + 1;

        // Format: PAY-YYYYMMDD-NNNNN (5-digit sequence)
        String reference = String.format("PAY-%s-%05d", datePrefix, nextSequence);

        log.debug("Generated payment reference: {}", reference);

        return reference;
    }
}
