package com.hustle.clinic.modules.prescription.service.impl;

import com.hustle.clinic.modules.prescription.dto.DispensePrescriptionRequest;
import com.hustle.clinic.modules.prescription.dto.PrescriptionItemResponse;
import com.hustle.clinic.modules.prescription.dto.PrescriptionResponse;
import com.hustle.clinic.modules.prescription.entity.Prescription;
import com.hustle.clinic.modules.prescription.entity.PrescriptionItem;
import com.hustle.clinic.modules.prescription.enums.PrescriptionStatus;
import com.hustle.clinic.modules.prescription.exception.InvalidPrescriptionStateException;
import com.hustle.clinic.modules.prescription.exception.PrescriptionNotFoundException;
import com.hustle.clinic.modules.prescription.mapper.PrescriptionMapper;
import com.hustle.clinic.modules.prescription.repository.PrescriptionItemRepository;
import com.hustle.clinic.modules.prescription.repository.PrescriptionRepository;
import com.hustle.clinic.modules.prescription.service.PrescriptionDispenseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of PrescriptionDispenseService
 * 
 * CRITICAL DISPENSING RULES:
 * 1. Only ISSUED prescriptions can be dispensed
 * 2. DISPENSED is FINAL state - no further modifications allowed
 * 3. All prescription items are marked as dispensed
 * 4. Pharmacist role required (TODO: validate when auth is implemented)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PrescriptionDispenseServiceImpl implements PrescriptionDispenseService {

    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final PrescriptionMapper prescriptionMapper;

    @Override
    @Transactional
    public PrescriptionResponse dispensePrescription(UUID clinicId, UUID prescriptionId,
                                                    UUID dispensedBy) {
        log.info("Dispensing prescription: {}, dispensedBy: {}", prescriptionId, dispensedBy);

        // 1. Get prescription and validate
        Prescription prescription = prescriptionRepository
            .findByIdAndClinicId(prescriptionId, clinicId)
            .orElseThrow(() -> new PrescriptionNotFoundException(
                "Prescription not found: " + prescriptionId));

        // 2. CRITICAL: Validate workflow transition to DISPENSED
        if (!prescription.canTransitionTo(PrescriptionStatus.DISPENSED)) {
            throw new InvalidPrescriptionStateException(
                "Cannot transition from " + prescription.getStatus() + " to DISPENSED. " +
                "Prescription must be ISSUED before dispensing.");
        }

        // TODO: Validate dispensedBy has Pharmacist role when authentication is implemented

        // 3. Get all prescription items
        List<PrescriptionItem> items = prescriptionItemRepository
            .findAllByPrescriptionId(prescriptionId);

        if (items.isEmpty()) {
            throw new IllegalStateException(
                "Cannot dispense prescription without items: " + prescriptionId);
        }

        // 4. Mark all items as dispensed
        items.forEach(item -> {
            item.markDispensed();
            log.debug("Marked item {} as dispensed", item.getId());
        });
        prescriptionItemRepository.saveAll(items);

        // 5. Update prescription status to DISPENSED
        prescription.setStatus(PrescriptionStatus.DISPENSED);

        Prescription updated = prescriptionRepository.save(prescription);

        log.info("Prescription DISPENSED: {} (FINAL state, {} items)", prescriptionId, items.size());

        // 6. Build response
        return buildFullResponse(updated, items);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionResponse> getPrescriptionsReadyForDispensing(UUID clinicId) {
        log.debug("Getting prescriptions ready for dispensing in clinic: {}", clinicId);

        List<Prescription> issuedPrescriptions = prescriptionRepository
            .findAllByClinicIdAndStatus(clinicId, PrescriptionStatus.ISSUED);

        log.debug("Found {} prescriptions ready for dispensing", issuedPrescriptions.size());

        return issuedPrescriptions.stream()
            .map(this::buildFullResponse)
            .collect(Collectors.toList());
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
