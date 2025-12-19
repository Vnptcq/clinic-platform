package com.hustle.clinic.modules.service.service.impl;

import com.hustle.clinic.modules.medical.dto.AddMedicalServiceRequest;
import com.hustle.clinic.modules.medical.dto.MedicalServiceResponse;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import com.hustle.clinic.modules.medical.entity.MedicalService;
import com.hustle.clinic.modules.medical.mapper.MedicalServiceMapper;
import com.hustle.clinic.modules.medical.repository.MedicalRecordRepository;
import com.hustle.clinic.modules.medical.repository.MedicalServiceRepository;
import com.hustle.clinic.modules.service.entity.ServiceCatalog;
import com.hustle.clinic.modules.service.entity.ServicePrice;
import com.hustle.clinic.modules.service.exception.ServiceNotActiveException;
import com.hustle.clinic.modules.service.exception.ServiceNotFoundException;
import com.hustle.clinic.modules.service.exception.ServicePriceNotFoundException;
import com.hustle.clinic.modules.service.exception.UnauthorizedServiceAccessException;
import com.hustle.clinic.modules.service.repository.ServiceCatalogRepository;
import com.hustle.clinic.modules.service.repository.ServicePriceRepository;
import com.hustle.clinic.modules.service.service.MedicalServiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of MedicalServiceService
 * Handles medical service addition with CRITICAL price snapshot logic
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MedicalServiceServiceImpl implements MedicalServiceService {

    private final MedicalServiceRepository medicalServiceRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final ServiceCatalogRepository serviceCatalogRepository;
    private final ServicePriceRepository servicePriceRepository;
    
    private final MedicalServiceMapper medicalServiceMapper;

    @Override
    @Transactional
    public MedicalServiceResponse addMedicalService(UUID clinicId, UUID medicalRecordId,
                                                   AddMedicalServiceRequest request) {
        log.info("Adding medical service to record: {}, service: {}",
            medicalRecordId, request.serviceCatalogId());

        // 1. Validate medical record exists and NOT finalized
        MedicalRecord record = medicalRecordRepository.findByIdAndClinicId(medicalRecordId, clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical record not found: " + medicalRecordId));

        if (Boolean.TRUE.equals(record.getIsFinalized())) {
            throw new IllegalStateException(
                "Cannot add service to finalized medical record: " + medicalRecordId);
        }

        // 2. Validate service catalog exists and is ACTIVE
        ServiceCatalog serviceCatalog = serviceCatalogRepository
            .findByIdAndClinicId(request.serviceCatalogId(), clinicId)
            .orElseThrow(() -> new ServiceNotFoundException(
                "Service catalog not found: " + request.serviceCatalogId()));

        if (!serviceCatalog.isActive()) {
            throw new ServiceNotActiveException(
                "Service is not active: " + serviceCatalog.getCode());
        }

        // 3. Check RBAC for controlled services
        // TODO: Get current user role from SecurityContext
        // For now, assume request contains performer info
        // If serviceCatalog.isControlled() == true, validate performer is Doctor
        if (serviceCatalog.needsDoctorAuth() && request.performerId() != null) {
            // TODO: Validate performer role is DOCTOR
            // This will be implemented when authentication is added
            log.debug("Controlled service requires doctor authorization");
        }

        // 4. CRITICAL: Fetch effective price snapshot
        LocalDate today = LocalDate.now();
        ServicePrice effectivePrice = servicePriceRepository
            .findEffectivePrice(clinicId, request.serviceCatalogId(),
                request.priceType(), today)
            .orElseThrow(() -> new ServicePriceNotFoundException(
                String.format("No effective price found for service: %s, priceType: %s, date: %s",
                    serviceCatalog.getCode(), request.priceType(), today)));

        // 5. Create MedicalService with price snapshot
        MedicalService medicalService = MedicalService.builder()
            .medicalRecordId(medicalRecordId)
            .serviceCatalogId(request.serviceCatalogId())
            .serviceId(serviceCatalog.getId())
            .unitPrice(effectivePrice.getAmount()) // SNAPSHOT
            .quantity(request.quantity())
            .totalPrice(effectivePrice.getAmount().multiply(
                BigDecimal.valueOf(request.quantity()))) // AUTO CALCULATE
            .performerId(request.performerId())
            .notes(request.notes())
            .build();

        MedicalService saved = medicalServiceRepository.save(medicalService);

        log.info("Medical service added successfully: {}, unitPrice: {}, totalPrice: {}",
            saved.getId(), saved.getUnitPrice(), saved.getTotalPrice());

        return medicalServiceMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalServiceResponse> getMedicalServicesByRecord(UUID clinicId,
                                                                   UUID medicalRecordId) {
        log.debug("Getting medical services for record: {}", medicalRecordId);

        // Validate record exists and belongs to clinic
        medicalRecordRepository.findByIdAndClinicId(medicalRecordId, clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical record not found: " + medicalRecordId));

        List<MedicalService> services = medicalServiceRepository
            .findAllByMedicalRecordId(medicalRecordId);

        return services.stream()
            .map(medicalServiceMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void removeMedicalService(UUID clinicId, UUID id) {
        log.info("Removing medical service: {}", id);

        MedicalService medicalService = medicalServiceRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical service not found: " + id));

        // Validate medical record NOT finalized
        MedicalRecord record = medicalRecordRepository
            .findByIdAndClinicId(medicalService.getMedicalRecordId(), clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Medical record not found: " + medicalService.getMedicalRecordId()));

        if (Boolean.TRUE.equals(record.getIsFinalized())) {
            throw new IllegalStateException(
                "Cannot remove service from finalized medical record");
        }

        medicalServiceRepository.delete(medicalService);

        log.info("Medical service removed: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateRecordTotal(UUID medicalRecordId) {
        log.debug("Calculating total for medical record: {}", medicalRecordId);

        List<MedicalService> services = medicalServiceRepository
            .findAllByMedicalRecordId(medicalRecordId);

        BigDecimal total = services.stream()
            .map(MedicalService::getTotalPrice)
            .filter(price -> price != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.debug("Total calculated: {} for {} services", total, services.size());

        return total;
    }
}
