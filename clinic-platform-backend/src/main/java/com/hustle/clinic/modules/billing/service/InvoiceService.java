package com.hustle.clinic.modules.billing.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.modules.appointment.entity.Appointment;
import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import com.hustle.clinic.modules.appointment.repository.AppointmentRepository;
import com.hustle.clinic.modules.billing.dto.CancelInvoiceRequest;
import com.hustle.clinic.modules.billing.dto.CreateInvoiceRequest;
import com.hustle.clinic.modules.billing.dto.InvoiceCalculationResult;
import com.hustle.clinic.modules.billing.dto.InvoiceItemResponse;
import com.hustle.clinic.modules.billing.dto.InvoiceResponse;
import com.hustle.clinic.modules.billing.dto.InvoiceSummaryResponse;
import com.hustle.clinic.modules.billing.dto.IssueInvoiceRequest;
import com.hustle.clinic.modules.billing.entity.Invoice;
import com.hustle.clinic.modules.billing.entity.InvoiceItem;
import com.hustle.clinic.modules.billing.enums.InvoiceItemSourceType;
import com.hustle.clinic.modules.billing.enums.InvoiceStatus;
import com.hustle.clinic.modules.billing.exception.AppointmentNotEligibleException;
import com.hustle.clinic.modules.billing.exception.EmptyInvoiceException;
import com.hustle.clinic.modules.billing.exception.InvalidInvoiceStateException;
import com.hustle.clinic.modules.billing.exception.InvoiceAlreadyExistsException;
import com.hustle.clinic.modules.billing.exception.InvoiceNotFoundException;
import com.hustle.clinic.modules.billing.mapper.InvoiceMapper;
import com.hustle.clinic.modules.billing.repository.InvoiceItemRepository;
import com.hustle.clinic.modules.billing.repository.InvoiceRepository;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import com.hustle.clinic.modules.medical.entity.MedicalService;
import com.hustle.clinic.modules.medical.repository.MedicalRecordRepository;
import com.hustle.clinic.modules.medical.repository.MedicalServiceRepository;
import com.hustle.clinic.modules.prescription.entity.Prescription;
import com.hustle.clinic.modules.prescription.entity.PrescriptionItem;
import com.hustle.clinic.modules.prescription.enums.PrescriptionStatus;
import com.hustle.clinic.modules.prescription.repository.PrescriptionItemRepository;
import com.hustle.clinic.modules.prescription.repository.PrescriptionRepository;
import com.hustle.clinic.modules.service.entity.ServiceCatalog;
import com.hustle.clinic.modules.service.repository.ServiceCatalogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Invoice Service Implementation - Phase 5.1 Billing Core
 * 
 * CRITICAL BUSINESS RULES:
 * 1. ONE invoice per appointment (UNIQUE constraint)
 * 2. Appointment must be COMPLETED
 * 3. MedicalRecord must be finalized
 * 4. Collect items from MedicalServices + Prescriptions
 * 5. Snapshot all prices (NO dynamic pricing)
 * 6. Strict workflow: DRAFT → ISSUED → PAID | CANCELLED
 * 7. ISSUED/PAID/CANCELLED invoices are IMMUTABLE
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicalServiceRepository medicalServiceRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final ServiceCatalogRepository serviceCatalogRepository;
    
    private final InvoiceCalculationService calculationService;
    private final InvoiceMapper invoiceMapper;

    /**
     * Create invoice for appointment
     * 
     * Workflow:
     * 1. Validate appointment is COMPLETED
     * 2. Validate medical record is finalized
     * 3. Check invoice doesn't already exist
     * 4. Collect medical services
     * 5. Collect prescription items
     * 6. Create invoice with DRAFT status
     * 7. Create invoice items with price snapshots
     * 8. Calculate totals
     */
    @Transactional
    public InvoiceResponse createInvoice(UUID clinicId, CreateInvoiceRequest request) {
        log.info("Creating invoice for appointment: {}", request.appointmentId());

        // 1. Validate appointment
        Appointment appointment = appointmentRepository
            .findByIdAndClinicId(request.appointmentId(), clinicId)
            .orElseThrow(() -> new AppointmentNotEligibleException(
                "Appointment not found: " + request.appointmentId()));

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new AppointmentNotEligibleException(
                "Appointment must be COMPLETED to create invoice. Current status: " + 
                appointment.getStatus());
        }

        // 2. Check if invoice already exists (ONE per appointment)
        if (invoiceRepository.existsByAppointmentIdAndClinicId(request.appointmentId(), clinicId)) {
            throw new InvoiceAlreadyExistsException(
                "Invoice already exists for appointment: " + request.appointmentId());
        }

        // 3. Find medical record
        MedicalRecord medicalRecord = medicalRecordRepository
            .findByAppointmentIdAndClinicId(request.appointmentId(), clinicId)
            .orElseThrow(() -> new AppointmentNotEligibleException(
                "Medical record not found for appointment: " + request.appointmentId()));

        // 4. Validate medical record is finalized
        if (!Boolean.TRUE.equals(medicalRecord.getIsFinalized())) {
            throw new AppointmentNotEligibleException(
                "Medical record must be finalized before creating invoice. Record ID: " + 
                medicalRecord.getId());
        }

        // 5. Create invoice with DRAFT status
        Invoice invoice = Invoice.builder()
            .clinicId(clinicId)
            .patientId(appointment.getPatientId())
            .appointmentId(request.appointmentId())
            .status(InvoiceStatus.DRAFT)
            .subtotalAmount(BigDecimal.ZERO)
            .taxAmount(BigDecimal.ZERO)
            .discountAmount(BigDecimal.ZERO)
            .insuranceCoveredAmount(BigDecimal.ZERO)
            .totalAmount(BigDecimal.ZERO)
            .build();

        Invoice savedInvoice = invoiceRepository.save(invoice);

        log.info("Invoice created: {}, status: DRAFT", savedInvoice.getId());

        // 6. Collect and create invoice items
        List<InvoiceItem> items = new ArrayList<>();

        // 6a. Add medical services
        List<MedicalService> medicalServices = medicalServiceRepository
            .findAllByMedicalRecordId(medicalRecord.getId());
        
        for (MedicalService medicalService : medicalServices) {
            InvoiceItem item = createMedicalServiceItem(savedInvoice.getId(), medicalService);
            items.add(item);
        }

        log.info("Added {} medical service items", medicalServices.size());

        // 6b. Add prescription items
        Prescription prescription = prescriptionRepository
            .findByMedicalRecordIdAndClinicId(medicalRecord.getId(), clinicId)
            .orElse(null);

        if (prescription != null && prescription.getStatus() == PrescriptionStatus.ISSUED) {
            List<PrescriptionItem> prescriptionItems = prescriptionItemRepository
                .findAllByPrescriptionId(prescription.getId());

            for (PrescriptionItem prescriptionItem : prescriptionItems) {
                InvoiceItem item = createPrescriptionItem(savedInvoice.getId(), prescriptionItem);
                items.add(item);
            }

            log.info("Added {} prescription items", prescriptionItems.size());
        }

        // 7. Validate we have items
        if (items.isEmpty()) {
            // Delete invoice if no items
            invoiceRepository.delete(savedInvoice);
            throw new EmptyInvoiceException(
                "Cannot create invoice without items. Medical record has no services or prescriptions.");
        }

        // 8. Calculate totals
        InvoiceCalculationResult calculation = calculationService.calculateInvoice(items);

        savedInvoice.setSubtotalAmount(calculation.subtotal());
        savedInvoice.setTaxAmount(calculation.tax());
        savedInvoice.setDiscountAmount(calculation.discount());
        savedInvoice.setInsuranceCoveredAmount(calculation.insurance());
        savedInvoice.setTotalAmount(calculation.total());

        Invoice updatedInvoice = invoiceRepository.save(savedInvoice);

        log.info("Invoice {} calculated: subtotal={}, total={}",
            updatedInvoice.getId(), calculation.subtotal(), calculation.total());

        return buildFullResponse(updatedInvoice, items);
    }

    /**
     * Issue invoice (DRAFT → ISSUED)
     * 
     * Workflow:
     * 1. Validate invoice is DRAFT
     * 2. Validate invoice has items
     * 3. Generate invoice number
     * 4. Set issued_at and issued_by
     * 5. Transition to ISSUED status
     * 6. Invoice becomes IMMUTABLE
     */
    @Transactional
    public InvoiceResponse issueInvoice(UUID clinicId, UUID invoiceId, 
                                       UUID issuedBy, IssueInvoiceRequest request) {
        log.info("Issuing invoice: {}, issuedBy: {}", invoiceId, issuedBy);

        Invoice invoice = getInvoiceEntity(clinicId, invoiceId);

        // Validate can transition to ISSUED
        if (!invoice.canTransitionTo(InvoiceStatus.ISSUED)) {
            throw new InvalidInvoiceStateException(
                "Cannot transition from " + invoice.getStatus() + " to ISSUED");
        }

        // Validate has items
        long itemCount = invoiceItemRepository.countByInvoiceId(invoiceId);
        if (itemCount == 0) {
            throw new EmptyInvoiceException(
                "Cannot issue invoice without items: " + invoiceId);
        }

        // Generate invoice number
        String invoiceNumber = generateInvoiceNumber();
        invoice.setInvoiceNumber(invoiceNumber);

        // Set issued metadata
        invoice.setIssuedAt(LocalDateTime.now());
        invoice.setIssuedBy(issuedBy);
        invoice.setStatus(InvoiceStatus.ISSUED);
        invoice.setUpdatedAt(LocalDateTime.now());

        Invoice updated = invoiceRepository.save(invoice);

        log.info("Invoice ISSUED: {}, number: {} (IMMUTABLE)", invoiceId, invoiceNumber);

        return buildFullResponse(updated);
    }

    /**
     * Cancel invoice
     * 
     * Workflow:
     * 1. Validate invoice is not PAID
     * 2. Set cancelled_reason
     * 3. Transition to CANCELLED status
     * 4. Invoice becomes IMMUTABLE
     */
    @Transactional
    public InvoiceResponse cancelInvoice(UUID clinicId, UUID invoiceId, 
                                        CancelInvoiceRequest request) {
        log.info("Cancelling invoice: {}, reason: {}", invoiceId, request.reason());

        Invoice invoice = getInvoiceEntity(clinicId, invoiceId);

        // Validate can transition to CANCELLED
        if (!invoice.canTransitionTo(InvoiceStatus.CANCELLED)) {
            throw new InvalidInvoiceStateException(
                "Cannot transition from " + invoice.getStatus() + " to CANCELLED");
        }

        invoice.setStatus(InvoiceStatus.CANCELLED);
        invoice.setCancelledReason(request.reason());
        invoice.setUpdatedAt(LocalDateTime.now());

        Invoice updated = invoiceRepository.save(invoice);

        log.info("Invoice CANCELLED: {}", invoiceId);

        return buildFullResponse(updated);
    }

    /**
     * Get invoice by ID
     */
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(UUID clinicId, UUID invoiceId) {
        log.debug("Getting invoice: {}", invoiceId);

        Invoice invoice = getInvoiceEntity(clinicId, invoiceId);

        return buildFullResponse(invoice);
    }

    /**
     * Get invoice by appointment ID
     */
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceByAppointmentId(UUID clinicId, UUID appointmentId) {
        log.debug("Getting invoice for appointment: {}", appointmentId);

        return invoiceRepository
            .findByAppointmentIdAndClinicId(appointmentId, clinicId)
            .map(this::buildFullResponse)
            .orElse(null);
    }

    /**
     * Get all invoices for patient
     */
    @Transactional(readOnly = true)
    public List<InvoiceSummaryResponse> getPatientInvoices(UUID clinicId, UUID patientId) {
        log.debug("Getting invoices for patient: {}", patientId);

        List<Invoice> invoices = invoiceRepository
            .findAllByPatientIdAndClinicId(patientId, clinicId);

        return invoices.stream()
            .map(invoiceMapper::toSummaryResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get all invoices by status
     */
    @Transactional(readOnly = true)
    public List<InvoiceSummaryResponse> getInvoicesByStatus(UUID clinicId, InvoiceStatus status) {
        log.debug("Getting invoices with status: {}", status);

        List<Invoice> invoices = invoiceRepository
            .findAllByClinicIdAndStatus(clinicId, status);

        return invoices.stream()
            .map(invoiceMapper::toSummaryResponse)
            .collect(Collectors.toList());
    }

    // ==================== HELPER METHODS ====================

    /**
     * Get invoice entity with validation
     */
    private Invoice getInvoiceEntity(UUID clinicId, UUID invoiceId) {
        return invoiceRepository.findByIdAndClinicId(invoiceId, clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException(
                "Invoice not found: " + invoiceId));
    }

    /**
     * Create invoice item from medical service
     */
    private InvoiceItem createMedicalServiceItem(UUID invoiceId, MedicalService medicalService) {
        // Get service catalog for description
        ServiceCatalog serviceCatalog = serviceCatalogRepository
            .findById(medicalService.getServiceCatalogId())
            .orElse(null);

        String description = serviceCatalog != null
            ? serviceCatalog.getName()
            : "Medical Service";

        // SNAPSHOT: Price from MedicalService.total_price
        InvoiceItem item = InvoiceItem.builder()
            .invoiceId(invoiceId)
            .sourceType(InvoiceItemSourceType.MEDICAL_SERVICE)
            .sourceId(medicalService.getId())
            .description(description)
            .quantity(medicalService.getQuantity())
            .unitPrice(medicalService.getTotalPrice())
            .amount(medicalService.getTotalPrice().multiply(
                BigDecimal.valueOf(medicalService.getQuantity())))
            .build();

        return invoiceItemRepository.save(item);
    }

    /**
     * Create invoice item from prescription item
     */
    private InvoiceItem createPrescriptionItem(UUID invoiceId, PrescriptionItem prescriptionItem) {
        // Get medication name from service catalog
        ServiceCatalog serviceCatalog = serviceCatalogRepository
            .findById(prescriptionItem.getServiceCatalogId())
            .orElse(null);

        String medicationName = serviceCatalog != null
            ? serviceCatalog.getName()
            : "Medication";

        String description = String.format("%s - %s %s for %d days",
            medicationName,
            prescriptionItem.getDosage(),
            prescriptionItem.getFrequency(),
            prescriptionItem.getDurationDays());

        // SNAPSHOT: Price from linked MedicalService
        MedicalService medicalService = medicalServiceRepository
            .findById(prescriptionItem.getMedicalServiceId())
            .orElseThrow(() -> new IllegalStateException(
                "MedicalService not found for prescription item: " + 
                prescriptionItem.getId()));

        InvoiceItem item = InvoiceItem.builder()
            .invoiceId(invoiceId)
            .sourceType(InvoiceItemSourceType.PRESCRIPTION)
            .sourceId(prescriptionItem.getId())
            .description(description)
            .quantity(prescriptionItem.getQuantity())
            .unitPrice(medicalService.getTotalPrice())
            .amount(medicalService.getTotalPrice().multiply(
                BigDecimal.valueOf(prescriptionItem.getQuantity())))
            .build();

        return invoiceItemRepository.save(item);
    }

    /**
     * Generate unique invoice number
     * Format: INV-{YYYYMM}-{sequence}
     * Example: INV-202512-00001
     */
    private String generateInvoiceNumber() {
        LocalDateTime now = LocalDateTime.now();
        String prefix = "INV-" + now.format(DateTimeFormatter.ofPattern("yyyyMM")) + "-";

        // Get max sequence for this month
        Integer maxSequence = invoiceRepository.getMaxSequenceForPrefix(prefix);
        int nextSequence = (maxSequence != null ? maxSequence : 0) + 1;

        String invoiceNumber = String.format("%s%05d", prefix, nextSequence);

        // Verify uniqueness (should be unique, but double-check)
        while (invoiceRepository.existsByInvoiceNumber(invoiceNumber)) {
            nextSequence++;
            invoiceNumber = String.format("%s%05d", prefix, nextSequence);
        }

        return invoiceNumber;
    }

    /**
     * Build full response with items
     */
    private InvoiceResponse buildFullResponse(Invoice invoice) {
        List<InvoiceItem> items = invoiceItemRepository.findAllByInvoiceId(invoice.getId());
        return buildFullResponse(invoice, items);
    }

    /**
     * Build full response with provided items
     */
    private InvoiceResponse buildFullResponse(Invoice invoice, List<InvoiceItem> items) {
        InvoiceResponse baseResponse = invoiceMapper.toResponse(invoice);

        List<InvoiceItemResponse> itemResponses = items.stream()
            .map(invoiceMapper::toItemResponse)
            .collect(Collectors.toList());

        return new InvoiceResponse(
            baseResponse.id(),
            baseResponse.clinicId(),
            baseResponse.patientId(),
            baseResponse.appointmentId(),
            baseResponse.invoiceNumber(),
            baseResponse.status(),
            baseResponse.subtotalAmount(),
            baseResponse.taxAmount(),
            baseResponse.discountAmount(),
            baseResponse.insuranceCoveredAmount(),
            baseResponse.totalAmount(),
            baseResponse.issuedAt(),
            baseResponse.issuedBy(),
            baseResponse.cancelledReason(),
            itemResponses,
            baseResponse.createdAt(),
            baseResponse.updatedAt()
        );
    }

    /**
     * Update invoice status to PAID (called by PaymentService)
     * 
     * CRITICAL: This method is called ONLY by PaymentService when invoice is fully paid
     * - Validates invoice exists and is ISSUED
     * - Transitions to PAID status
     * - Does NOT validate payment amounts (PaymentService already validated)
     * - Does NOT modify invoice amounts (invoice total is SOURCE OF TRUTH)
     * 
     * Integration pattern:
     * - PaymentService calculates totalPaid from COMPLETED payments
     * - When totalPaid == invoice.total, PaymentService calls this method
     * - InvoiceService does NOT know about Payment entity
     * 
     * @param clinicId - Clinic ID for security check
     * @param invoiceId - Invoice to mark as PAID
     * @throws InvoiceNotFoundException if invoice not found
     * @throws InvalidInvoiceStateException if invoice is not ISSUED
     */
    @Transactional
    public void updateInvoiceStatusToPaid(UUID clinicId, UUID invoiceId) {
        log.info("Updating invoice {} to PAID status (called by PaymentService)", invoiceId);

        // 1. Find invoice
        Invoice invoice = invoiceRepository.findByIdAndClinicId(invoiceId, clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException("Invoice not found: " + invoiceId));

        // 2. Validate invoice is ISSUED
        if (invoice.getStatus() != InvoiceStatus.ISSUED) {
            throw new InvalidInvoiceStateException(
                "Cannot mark invoice as PAID. Current status: " + invoice.getStatus() + 
                ". Only ISSUED invoices can be marked as PAID."
            );
        }

        // 3. Update status to PAID
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setUpdatedAt(LocalDateTime.now());

        invoiceRepository.save(invoice);

        log.info("Invoice {} successfully marked as PAID", invoiceId);
    }
}
