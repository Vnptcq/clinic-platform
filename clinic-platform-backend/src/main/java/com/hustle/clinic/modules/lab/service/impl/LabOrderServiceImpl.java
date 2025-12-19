package com.hustle.clinic.modules.lab.service.impl;

import com.hustle.clinic.modules.lab.dto.AddLabOrderItemRequest;
import com.hustle.clinic.modules.lab.dto.CreateLabOrderRequest;
import com.hustle.clinic.modules.lab.dto.LabOrderItemResponse;
import com.hustle.clinic.modules.lab.dto.LabOrderResponse;
import com.hustle.clinic.modules.lab.entity.LabOrder;
import com.hustle.clinic.modules.lab.entity.LabOrderItem;
import com.hustle.clinic.modules.lab.enums.LabOrderStatus;
import com.hustle.clinic.modules.lab.enums.LabTestStatus;
import com.hustle.clinic.modules.lab.exception.InvalidLabServiceException;
import com.hustle.clinic.modules.lab.exception.InvalidLabWorkflowException;
import com.hustle.clinic.modules.lab.exception.LabOrderNotFoundException;
import com.hustle.clinic.modules.lab.exception.LabOrderVerifiedException;
import com.hustle.clinic.modules.lab.mapper.LabOrderMapper;
import com.hustle.clinic.modules.lab.repository.LabOrderItemRepository;
import com.hustle.clinic.modules.lab.repository.LabOrderRepository;
import com.hustle.clinic.modules.lab.service.LabOrderService;
import com.hustle.clinic.modules.medical.dto.AddMedicalServiceRequest;
import com.hustle.clinic.modules.medical.dto.MedicalServiceResponse;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import com.hustle.clinic.modules.medical.repository.MedicalRecordRepository;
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
 * Implementation of LabOrderService
 * 
 * CRITICAL WORKFLOW RULES:
 * 1. Strict state transitions: CREATED → COLLECTED → PROCESSING → COMPLETED → VERIFIED
 * 2. After VERIFIED: Everything is IMMUTABLE
 * 3. Integration with MedicalServiceService for price snapshots (NO duplication)
 * 4. ServiceCatalog.service_type MUST be LAB
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LabOrderServiceImpl implements LabOrderService {

    private final LabOrderRepository labOrderRepository;
    private final LabOrderItemRepository labOrderItemRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final ServiceCatalogRepository serviceCatalogRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    
    private final MedicalServiceService medicalServiceService; // REUSE for price snapshots
    
    private final LabOrderMapper labOrderMapper;

    @Override
    @Transactional
    public LabOrderResponse createLabOrder(UUID clinicId, UUID medicalRecordId,
                                          UUID orderedBy, CreateLabOrderRequest request) {
        log.info("Creating lab order for medical record: {}, orderedBy: {}, items: {}",
            medicalRecordId, orderedBy, request.items().size());

        // 1. CRITICAL: Validate medical record NOT finalized
        MedicalRecord medicalRecord = medicalRecordRepository
            .findByIdAndClinicId(medicalRecordId, clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical record not found: " + medicalRecordId));

        if (Boolean.TRUE.equals(medicalRecord.getIsFinalized())) {
            throw new IllegalStateException(
                "Cannot create lab order for finalized medical record: " + medicalRecordId);
        }

        // 2. Create LabOrder with CREATED status
        LabOrder labOrder = LabOrder.builder()
            .clinicId(clinicId)
            .medicalRecordId(medicalRecordId)
            .orderedBy(orderedBy)
            .status(LabOrderStatus.CREATED)
            .notes(request.notes())
            .build();

        LabOrder savedOrder = labOrderRepository.save(labOrder);

        log.info("Lab order created: {}, status: CREATED", savedOrder.getId());

        // 3. Create LabOrderItems with MedicalService integration
        List<LabOrderItem> items = new ArrayList<>();
        for (AddLabOrderItemRequest itemRequest : request.items()) {
            LabOrderItem item = createLabOrderItem(clinicId, savedOrder.getId(),
                medicalRecordId, itemRequest);
            items.add(item);
        }

        log.info("Created {} lab order items with medical service snapshots", items.size());

        // 4. Build response
        LabOrderResponse response = labOrderMapper.toResponse(savedOrder);
        
        // Manually set items (mapper ignores them)
        List<LabOrderItemResponse> itemResponses = items.stream()
            .map(labOrderMapper::toItemResponse)
            .collect(Collectors.toList());
        
        return new LabOrderResponse(
            response.id(),
            response.clinicId(),
            response.medicalRecordId(),
            response.orderedBy(),
            response.status(),
            response.orderedAt(),
            response.verifiedBy(),
            response.verifiedAt(),
            response.notes(),
            itemResponses, // Set items
            response.createdAt(),
            response.updatedAt()
        );
    }

    @Override
    @Transactional
    public LabOrderItemResponse addLabOrderItem(UUID clinicId, UUID labOrderId,
                                               AddLabOrderItemRequest request) {
        log.info("Adding lab order item to order: {}, service: {}",
            labOrderId, request.serviceCatalogId());

        // 1. Validate lab order exists and NOT verified
        LabOrder labOrder = labOrderRepository.findByIdAndClinicId(labOrderId, clinicId)
            .orElseThrow(() -> new LabOrderNotFoundException(
                "Lab order not found: " + labOrderId));

        if (!labOrder.isModifiable()) {
            throw new LabOrderVerifiedException(
                "Cannot add items to verified lab order: " + labOrderId);
        }

        // 2. Create lab order item with medical service
        LabOrderItem item = createLabOrderItem(clinicId, labOrderId,
            labOrder.getMedicalRecordId(), request);

        log.info("Lab order item added: {}", item.getId());

        return labOrderMapper.toItemResponse(item);
    }

    /**
     * CRITICAL HELPER: Creates LabOrderItem with MedicalService integration
     * 
     * REUSES MedicalServiceService for price snapshot (NO duplication)
     */
    private LabOrderItem createLabOrderItem(UUID clinicId, UUID labOrderId,
                                           UUID medicalRecordId,
                                           AddLabOrderItemRequest request) {
        // 1. Validate ServiceCatalog is LAB type
        ServiceCatalog serviceCatalog = serviceCatalogRepository
            .findByIdAndClinicId(request.serviceCatalogId(), clinicId)
            .orElseThrow(() -> new ServiceNotFoundException(
                "Service catalog not found: " + request.serviceCatalogId()));

        // Get service category to check service type
        ServiceCategory serviceCategory = serviceCategoryRepository
            .findByIdAndClinicId(serviceCatalog.getCategoryId(), clinicId)
            .orElseThrow(() -> new ServiceNotFoundException(
                "Service category not found: " + serviceCatalog.getCategoryId()));

        if (serviceCategory.getServiceType() != ServiceType.LAB) {
            throw new InvalidLabServiceException(
                "Service is not a LAB type: " + serviceCatalog.getCode() +
                " (type: " + serviceCategory.getServiceType() + ")");
        }

        // 2. CRITICAL: Create MedicalService with price snapshot via existing service
        // This REUSES Phase 4.2 logic - NO duplication
        AddMedicalServiceRequest medicalServiceRequest = new AddMedicalServiceRequest(
            request.serviceCatalogId(),
            null, // performerId - lab tech will be assigned later
            request.quantity(),
            PriceType.BASE, // Lab tests typically use BASE pricing
            "Lab test: " + serviceCatalog.getName()
        );

        MedicalServiceResponse medicalServiceResponse = medicalServiceService
            .addMedicalService(clinicId, medicalRecordId, medicalServiceRequest);

        log.debug("Created medical service snapshot: {}, price: {}",
            medicalServiceResponse.id(), medicalServiceResponse.totalPrice());

        // 3. Create LabOrderItem linked to MedicalService
        LabOrderItem labOrderItem = LabOrderItem.builder()
            .labOrderId(labOrderId)
            .serviceCatalogId(request.serviceCatalogId())
            .medicalServiceId(medicalServiceResponse.id()) // LINK to price snapshot
            .sampleType(request.sampleType())
            .priority(request.priority())
            .status(LabTestStatus.PENDING)
            .build();

        return labOrderItemRepository.save(labOrderItem);
    }

    @Override
    @Transactional
    public LabOrderResponse collectSamples(UUID clinicId, UUID labOrderId) {
        log.info("Collecting samples for lab order: {}", labOrderId);

        LabOrder labOrder = getLabOrderEntity(clinicId, labOrderId);

        // Validate workflow transition
        if (!labOrder.canTransitionTo(LabOrderStatus.COLLECTED)) {
            throw new InvalidLabWorkflowException(
                "Cannot transition from " + labOrder.getStatus() + " to COLLECTED");
        }

        labOrder.setStatus(LabOrderStatus.COLLECTED);
        labOrder.setUpdatedAt(LocalDateTime.now());

        LabOrder updated = labOrderRepository.save(labOrder);

        log.info("Lab order status updated: {} → COLLECTED", labOrderId);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional
    public LabOrderResponse startProcessing(UUID clinicId, UUID labOrderId) {
        log.info("Starting processing for lab order: {}", labOrderId);

        LabOrder labOrder = getLabOrderEntity(clinicId, labOrderId);

        // Validate workflow transition
        if (!labOrder.canTransitionTo(LabOrderStatus.PROCESSING)) {
            throw new InvalidLabWorkflowException(
                "Cannot transition from " + labOrder.getStatus() + " to PROCESSING");
        }

        labOrder.setStatus(LabOrderStatus.PROCESSING);
        labOrder.setUpdatedAt(LocalDateTime.now());

        LabOrder updated = labOrderRepository.save(labOrder);

        log.info("Lab order status updated: {} → PROCESSING", labOrderId);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional
    public LabOrderResponse completeOrder(UUID clinicId, UUID labOrderId) {
        log.info("Completing lab order: {}", labOrderId);

        LabOrder labOrder = getLabOrderEntity(clinicId, labOrderId);

        // Validate workflow transition
        if (!labOrder.canTransitionTo(LabOrderStatus.COMPLETED)) {
            throw new InvalidLabWorkflowException(
                "Cannot transition from " + labOrder.getStatus() + " to COMPLETED");
        }

        // OPTIONAL: Validate all items have results
        boolean hasUncompletedItems = labOrderItemRepository
            .existsByLabOrderIdAndStatusNot(labOrderId, LabTestStatus.COMPLETED);

        if (hasUncompletedItems) {
            log.warn("Completing order with uncompleted items: {}", labOrderId);
        }

        labOrder.setStatus(LabOrderStatus.COMPLETED);
        labOrder.setUpdatedAt(LocalDateTime.now());

        LabOrder updated = labOrderRepository.save(labOrder);

        log.info("Lab order status updated: {} → COMPLETED", labOrderId);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional
    public LabOrderResponse verifyLabOrder(UUID clinicId, UUID labOrderId, UUID verifiedBy) {
        log.info("Verifying lab order: {}, verifiedBy: {}", labOrderId, verifiedBy);

        LabOrder labOrder = getLabOrderEntity(clinicId, labOrderId);

        // CRITICAL: Validate workflow transition to VERIFIED (FINAL)
        if (!labOrder.canTransitionTo(LabOrderStatus.VERIFIED)) {
            throw new InvalidLabWorkflowException(
                "Cannot transition from " + labOrder.getStatus() + " to VERIFIED");
        }

        // TODO: Validate verifiedBy has Doctor role when authentication is implemented

        labOrder.setStatus(LabOrderStatus.VERIFIED);
        labOrder.setVerifiedBy(verifiedBy);
        labOrder.setVerifiedAt(LocalDateTime.now());
        labOrder.setUpdatedAt(LocalDateTime.now());

        LabOrder updated = labOrderRepository.save(labOrder);

        log.info("Lab order VERIFIED: {} (IMMUTABLE)", labOrderId);

        return buildFullResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public LabOrderResponse getLabOrderById(UUID clinicId, UUID labOrderId) {
        log.debug("Getting lab order: {}", labOrderId);

        LabOrder labOrder = getLabOrderEntity(clinicId, labOrderId);

        return buildFullResponse(labOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabOrderResponse> getLabOrdersByMedicalRecord(UUID clinicId,
                                                              UUID medicalRecordId) {
        log.debug("Getting lab orders for medical record: {}", medicalRecordId);

        // Validate medical record exists
        medicalRecordRepository.findByIdAndClinicId(medicalRecordId, clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical record not found: " + medicalRecordId));

        List<LabOrder> orders = labOrderRepository
            .findAllByMedicalRecordIdAndClinicId(medicalRecordId, clinicId);

        return orders.stream()
            .map(this::buildFullResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LabOrderItemResponse> getLabOrderItems(UUID clinicId, UUID labOrderId) {
        log.debug("Getting lab order items for order: {}", labOrderId);

        // Validate lab order exists
        getLabOrderEntity(clinicId, labOrderId);

        List<LabOrderItem> items = labOrderItemRepository
            .findAllByLabOrderId(labOrderId);

        return items.stream()
            .map(labOrderMapper::toItemResponse)
            .collect(Collectors.toList());
    }

    /**
     * Helper: Get lab order entity with validation
     */
    private LabOrder getLabOrderEntity(UUID clinicId, UUID labOrderId) {
        return labOrderRepository.findByIdAndClinicId(labOrderId, clinicId)
            .orElseThrow(() -> new LabOrderNotFoundException(
                "Lab order not found: " + labOrderId));
    }

    /**
     * Helper: Build full response with items
     */
    private LabOrderResponse buildFullResponse(LabOrder labOrder) {
        LabOrderResponse baseResponse = labOrderMapper.toResponse(labOrder);
        
        List<LabOrderItem> items = labOrderItemRepository
            .findAllByLabOrderId(labOrder.getId());
        
        List<LabOrderItemResponse> itemResponses = items.stream()
            .map(labOrderMapper::toItemResponse)
            .collect(Collectors.toList());
        
        return new LabOrderResponse(
            baseResponse.id(),
            baseResponse.clinicId(),
            baseResponse.medicalRecordId(),
            baseResponse.orderedBy(),
            baseResponse.status(),
            baseResponse.orderedAt(),
            baseResponse.verifiedBy(),
            baseResponse.verifiedAt(),
            baseResponse.notes(),
            itemResponses,
            baseResponse.createdAt(),
            baseResponse.updatedAt()
        );
    }
}
