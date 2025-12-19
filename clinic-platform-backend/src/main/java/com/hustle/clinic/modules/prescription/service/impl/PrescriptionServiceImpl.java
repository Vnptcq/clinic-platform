package com.hustle.clinic.modules.prescription.service.impl;

import com.hustle.clinic.modules.medical.dto.AddMedicalServiceRequest;
import com.hustle.clinic.modules.medical.dto.MedicalServiceResponse;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import com.hustle.clinic.modules.medical.repository.MedicalRecordRepository;
import com.hustle.clinic.modules.prescription.dto.AddPrescriptionItemRequest;
import com.hustle.clinic.modules.prescription.dto.CancelPrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.CreatePrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.PrescriptionItemResponse;
import com.hustle.clinic.modules.prescription.dto.PrescriptionResponse;
import com.hustle.clinic.modules.prescription.dto.UpdatePrescriptionItemRequest;
import com.hustle.clinic.modules.prescription.entity.Prescription;
import com.hustle.clinic.modules.prescription.entity.PrescriptionItem;
import com.hustle.clinic.modules.prescription.enums.PrescriptionStatus;
import com.hustle.clinic.modules.prescription.exception.InvalidMedicationServiceException;
import com.hustle.clinic.modules.prescription.exception.InvalidPrescriptionStateException;
import com.hustle.clinic.modules.prescription.exception.PrescriptionAlreadyIssuedException;
import com.hustle.clinic.modules.prescription.exception.PrescriptionNotFoundException;
import com.hustle.clinic.modules.prescription.mapper.PrescriptionMapper;
import com.hustle.clinic.modules.prescription.repository.PrescriptionItemRepository;
import com.hustle.clinic.modules.prescription.repository.PrescriptionRepository;
import com.hustle.clinic.modules.prescription.service.PrescriptionService;
import com.hustle.clinic.modules.service.entity.ServiceCatalog;
import com.hustle.clinic.modules.service.entity.ServiceCategory;
import com.hustle.clinic.modules.service.enums.PriceType;
import com.hustle.clinic.modules.service.enums.ServiceType;
import com.hustle.clinic.modules.service.exception.ServiceNotFoundException;
import com.hustle.clinic.modules.service.repository.ServiceCatalogRepository;
import com.hustle.clinic.modules.service.repository.ServiceCategoryRepository;
import com.hustle.clinic.modules.service.service.MedicalServiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of PrescriptionService
 * 
 * CRITICAL WORKFLOW RULES:
 * 1. Strict state machine: DRAFT → ISSUED → DISPENSED (or CANCELLED)
 * 2. DRAFT: Content modifiable
 * 3. ISSUED/DISPENSED: IMMUTABLE
 * 4. Integration with MedicalServiceService for price snapshots (NO duplication)
 * 5. ServiceCatalog.service_type MUST be MEDICATION (via ServiceCategory)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final ServiceCatalogRepository serviceCatalogRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    
    private final MedicalServiceService medicalServiceService; // REUSE for price snapshots
    
    private final PrescriptionMapper prescriptionMapper;

    @Override
    @Transactional
    public PrescriptionResponse createPrescription(UUID clinicId, UUID medicalRecordId,
                                                  UUID prescribedBy, CreatePrescriptionRequest request) {
        log.info("Creating prescription for medical record: {}, prescribedBy: {}, items: {}",
            medicalRecordId, prescribedBy, request.items().size());

        // 1. CRITICAL: Validate medical record NOT finalized
        MedicalRecord medicalRecord = medicalRecordRepository
            .findByIdAndClinicId(medicalRecordId, clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical record not found: " + medicalRecordId));

        if (Boolean.TRUE.equals(medicalRecord.getIsFinalized())) {
            throw new IllegalStateException(
                "Cannot create prescription for finalized medical record: " + medicalRecordId);
        }

        // 2. Check if prescription already exists (ONE per medical record)
        if (prescriptionRepository.existsByMedicalRecordIdAndClinicId(medicalRecordId, clinicId)) {
            throw new IllegalStateException(
                "Prescription already exists for medical record: " + medicalRecordId);
        }

        // 3. Create Prescription with DRAFT status
        Prescription prescription = Prescription.builder()
            .clinicId(clinicId)
            .medicalRecordId(medicalRecordId)
            .prescribedBy(prescribedBy)
            .status(PrescriptionStatus.DRAFT)
            .build();

        Prescription savedPrescription = prescriptionRepository.save(prescription);

        log.info("Prescription created: {}, status: DRAFT", savedPrescription.getId());

        // 4. Create PrescriptionItems with MedicalService integration
        List<PrescriptionItem> items = new ArrayList<>();
        for (AddPrescriptionItemRequest itemRequest : request.items()) {
            PrescriptionItem item = createPrescriptionItem(clinicId, savedPrescription.getId(),
                medicalRecordId, itemRequest);
            items.add(item);
        }

        log.info("Created {} prescription items with medical service snapshots", items.size());

        // 5. Build response
        return buildFullResponse(savedPrescription, items);
    }

    @Override
    @Transactional
    public PrescriptionItemResponse addPrescriptionItem(UUID clinicId, UUID prescriptionId,
                                                       AddPrescriptionItemRequest request) {
        log.info("Adding prescription item to prescription: {}, service: {}",
            prescriptionId, request.serviceCatalogId());

        // 1. Validate prescription exists and is DRAFT
        Prescription prescription = getPrescriptionEntity(clinicId, prescriptionId);

        if (!prescription.isModifiable()) {
            throw new PrescriptionAlreadyIssuedException(
                "Cannot add items to non-DRAFT prescription: " + prescriptionId +
                " (status: " + prescription.getStatus() + ")");
        }

        // 2. Create prescription item with medical service
        PrescriptionItem item = createPrescriptionItem(clinicId, prescriptionId,
            prescription.getMedicalRecordId(), request);

        log.info("Prescription item added: {}", item.getId());

        return prescriptionMapper.toItemResponse(item);
    }

    /**
     * CRITICAL HELPER: Creates PrescriptionItem with MedicalService integration
     * 
     * REUSES MedicalServiceService for price snapshot (NO duplication)
     */
    private PrescriptionItem createPrescriptionItem(UUID clinicId, UUID prescriptionId,
                                                   UUID medicalRecordId,
                                                   AddPrescriptionItemRequest request) {
        // 1. Validate ServiceCatalog is MEDICATION type
        ServiceCatalog serviceCatalog = serviceCatalogRepository
            .findByIdAndClinicId(request.serviceCatalogId(), clinicId)
            .orElseThrow(() -> new ServiceNotFoundException(
                "Service catalog not found: " + request.serviceCatalogId()));

        // Get service category to check service type
        ServiceCategory serviceCategory = serviceCategoryRepository
            .findByIdAndClinicId(serviceCatalog.getCategoryId(), clinicId)
            .orElseThrow(() -> new ServiceNotFoundException(
                "Service category not found: " + serviceCatalog.getCategoryId()));

        if (serviceCategory.getServiceType() != ServiceType.MEDICATION) {
            throw new InvalidMedicationServiceException(
                "Service is not a MEDICATION type: " + serviceCatalog.getCode() +
                " (type: " + serviceCategory.getServiceType() + ")");
        }

        // 2. Check for controlled medication (TODO: validate Doctor role when auth added)
        if (serviceCatalog.needsDoctorAuth()) {
            log.debug("Controlled medication requires doctor authorization: {}",
                serviceCatalog.getCode());
            // TODO: Validate user has Doctor role when authentication is implemented
        }

        // 3. CRITICAL: Create MedicalService with price snapshot via existing service
        // This REUSES Phase 4.2 logic - NO duplication
        AddMedicalServiceRequest medicalServiceRequest = new AddMedicalServiceRequest(
            request.serviceCatalogId(),
            null, // performerId - will be pharmacist when dispensed
            request.quantity(),
            PriceType.BASE, // Medications typically use BASE pricing
            String.format("Medication: %s - %s %s for %d days",
                serviceCatalog.getName(), request.dosage(), request.frequency(), request.durationDays())
        );

        MedicalServiceResponse medicalServiceResponse = medicalServiceService
            .addMedicalService(clinicId, medicalRecordId, medicalServiceRequest);

        log.debug("Created medical service snapshot: {}, price: {}",
            medicalServiceResponse.id(), medicalServiceResponse.totalPrice());

        // 4. Create PrescriptionItem linked to MedicalService
        PrescriptionItem prescriptionItem = PrescriptionItem.builder()
            .prescriptionId(prescriptionId)
            .serviceCatalogId(request.serviceCatalogId())
            .medicalServiceId(medicalServiceResponse.id()) // LINK to price snapshot
            .dosage(request.dosage())
            .frequency(request.frequency())
            .durationDays(request.durationDays())
            .quantity(request.quantity())
            .notes(request.notes())
            .isDispensed(false)
            .build();

        return prescriptionItemRepository.save(prescriptionItem);
    }

    @Override
    @Transactional
    public PrescriptionItemResponse updatePrescriptionItem(UUID clinicId, UUID itemId,
                                                          UpdatePrescriptionItemRequest request) {
        log.info("Updating prescription item: {}", itemId);

        // 1. Get item
        PrescriptionItem item = prescriptionItemRepository.findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Prescription item not found: " + itemId));

        // 2. Validate prescription is DRAFT
        Prescription prescription = getPrescriptionEntity(clinicId, item.getPrescriptionId());

        if (!prescription.isModifiable()) {
            throw new PrescriptionAlreadyIssuedException(
                "Cannot update items in non-DRAFT prescription: " + prescription.getId() +
                " (status: " + prescription.getStatus() + ")");
        }

        // 3. Update item fields
        item.setDosage(request.dosage());
        item.setFrequency(request.frequency());
        item.setDurationDays(request.durationDays());
        item.setQuantity(request.quantity());
        item.setNotes(request.notes());

        // NOTE: Quantity change should update MedicalService, but for simplicity,
        // we keep the original snapshot. In production, consider updating MedicalService.

        PrescriptionItem updated = prescriptionItemRepository.save(item);

        log.info("Prescription item updated: {}", itemId);

        return prescriptionMapper.toItemResponse(updated);
    }

    @Override
    @Transactional
    public void deletePrescriptionItem(UUID clinicId, UUID itemId) {
        log.info("Deleting prescription item: {}", itemId);

        // 1. Get item
        PrescriptionItem item = prescriptionItemRepository.findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Prescription item not found: " + itemId));

        // 2. Validate prescription is DRAFT
        Prescription prescription = getPrescriptionEntity(clinicId, item.getPrescriptionId());

        if (!prescription.isModifiable()) {
            throw new PrescriptionAlreadyIssuedException(
                "Cannot delete items from non-DRAFT prescription: " + prescription.getId() +
                " (status: " + prescription.getStatus() + ")");
        }

        // 3. Soft delete
        item.setDeletedAt(LocalDateTime.now());
        prescriptionItemRepository.save(item);

        // NOTE: Consider deleting associated MedicalService as well in production

        log.info("Prescription item deleted: {}", itemId);
    }

    @Override
    @Transactional
    public PrescriptionResponse issuePrescription(UUID clinicId, UUID prescriptionId, UUID issuedBy) {
        log.info("Issuing prescription: {}, issuedBy: {}", prescriptionId, issuedBy);

        Prescription prescription = getPrescriptionEntity(clinicId, prescriptionId);

        // CRITICAL: Validate workflow transition to ISSUED
        if (!prescription.canTransitionTo(PrescriptionStatus.ISSUED)) {
            throw new InvalidPrescriptionStateException(
                "Cannot transition from " + prescription.getStatus() + " to ISSUED");
        }

        // Validate prescription has items
        long itemCount = prescriptionItemRepository.countByPrescriptionId(prescriptionId);
        if (itemCount == 0) {
            throw new IllegalStateException(
                "Cannot issue prescription without items: " + prescriptionId);
        }

        // TODO: Validate issuedBy has Doctor role when authentication is implemented

        prescription.setStatus(PrescriptionStatus.ISSUED);
        prescription.setIssuedAt(LocalDateTime.now());

        Prescription updated = prescriptionRepository.save(prescription);

        log.info("Prescription ISSUED: {} (IMMUTABLE)", prescriptionId);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional
    public PrescriptionResponse cancelPrescription(UUID clinicId, UUID prescriptionId,
                                                  CancelPrescriptionRequest request) {
        log.info("Cancelling prescription: {}", prescriptionId);

        Prescription prescription = getPrescriptionEntity(clinicId, prescriptionId);

        // Validate workflow transition to CANCELLED
        if (!prescription.canTransitionTo(PrescriptionStatus.CANCELLED)) {
            throw new InvalidPrescriptionStateException(
                "Cannot transition from " + prescription.getStatus() + " to CANCELLED");
        }

        prescription.setStatus(PrescriptionStatus.CANCELLED);
        prescription.setCancelledAt(LocalDateTime.now());
        prescription.setCancelledReason(request.reason());

        Prescription updated = prescriptionRepository.save(prescription);

        log.info("Prescription CANCELLED: {}", prescriptionId);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionById(UUID clinicId, UUID prescriptionId) {
        log.debug("Getting prescription: {}", prescriptionId);

        Prescription prescription = getPrescriptionEntity(clinicId, prescriptionId);

        return buildFullResponse(prescription);
    }

    @Override
    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionByMedicalRecord(UUID clinicId, UUID medicalRecordId) {
        log.debug("Getting prescription for medical record: {}", medicalRecordId);

        return prescriptionRepository
            .findByMedicalRecordIdAndClinicId(medicalRecordId, clinicId)
            .map(this::buildFullResponse)
            .orElse(null);
    }

    /**
     * Helper: Get prescription entity with validation
     */
    private Prescription getPrescriptionEntity(UUID clinicId, UUID prescriptionId) {
        return prescriptionRepository.findByIdAndClinicId(prescriptionId, clinicId)
            .orElseThrow(() -> new PrescriptionNotFoundException(
                "Prescription not found: " + prescriptionId));
    }

    /**
     * Helper: Build full response with items
     */
    private PrescriptionResponse buildFullResponse(Prescription prescription) {
        List<PrescriptionItem> items = prescriptionItemRepository
            .findAllByPrescriptionId(prescription.getId());
        
        return buildFullResponse(prescription, items);
    }

    /**
     * Helper: Build full response with provided items
     */
    private PrescriptionResponse buildFullResponse(Prescription prescription,
                                                   List<PrescriptionItem> items) {
        PrescriptionResponse baseResponse = prescriptionMapper.toResponse(prescription);
        
        List<PrescriptionItemResponse> itemResponses = items.stream()
            .map(prescriptionMapper::toItemResponse)
            .collect(Collectors.toList());
        
        return new PrescriptionResponse(
            baseResponse.id(),
            baseResponse.clinicId(),
            baseResponse.medicalRecordId(),
            baseResponse.prescribedBy(),
            baseResponse.status(),
            baseResponse.issuedAt(),
            baseResponse.cancelledAt(),
            baseResponse.cancelledReason(),
            itemResponses,
            baseResponse.createdAt(),
            baseResponse.updatedAt()
        );
    }
}
