package com.hustle.clinic.modules.service.service.impl;

import com.hustle.clinic.modules.service.dto.*;
import com.hustle.clinic.modules.service.entity.ServiceCatalog;
import com.hustle.clinic.modules.service.entity.ServiceCategory;
import com.hustle.clinic.modules.service.entity.ServicePrice;
import com.hustle.clinic.modules.service.enums.ServiceStatus;
import com.hustle.clinic.modules.service.exception.PriceDateOverlapException;
import com.hustle.clinic.modules.service.exception.ServiceNotFoundException;
import com.hustle.clinic.modules.service.mapper.ServiceCatalogMapper;
import com.hustle.clinic.modules.service.mapper.ServiceCategoryMapper;
import com.hustle.clinic.modules.service.repository.ServiceCatalogRepository;
import com.hustle.clinic.modules.service.repository.ServiceCategoryRepository;
import com.hustle.clinic.modules.service.repository.ServicePriceRepository;
import com.hustle.clinic.modules.service.service.ServiceCatalogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of ServiceCatalogService
 * Manages service catalog, categories, and pricing
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceCatalogServiceImpl implements ServiceCatalogService {

    private final ServiceCatalogRepository serviceCatalogRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final ServicePriceRepository servicePriceRepository;
    
    private final ServiceCatalogMapper serviceCatalogMapper;
    private final ServiceCategoryMapper serviceCategoryMapper;

    @Override
    @Transactional
    public ServiceCategoryResponse createCategory(UUID clinicId, CreateServiceCategoryRequest request) {
        log.info("Creating service category: {} for clinic: {}", request.code(), clinicId);

        // Check code uniqueness
        if (serviceCategoryRepository.existsByCode(request.code())) {
            throw new IllegalStateException("Service category code already exists: " + request.code());
        }

        ServiceCategory category = serviceCategoryMapper.toEntity(request);
        category.setClinicId(clinicId);
        category.setIsActive(true);
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());

        ServiceCategory saved = serviceCategoryRepository.save(category);
        log.info("Service category created successfully: {}", saved.getId());

        return serviceCategoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ServiceResponse createService(UUID clinicId, CreateServiceRequest request) {
        log.info("Creating service: {} for clinic: {}", request.code(), clinicId);

        // Check code uniqueness
        if (serviceCatalogRepository.existsByCode(request.code())) {
            throw new IllegalStateException("Service code already exists: " + request.code());
        }

        // Validate category exists
        serviceCategoryRepository.findByIdAndClinicId(request.categoryId(), clinicId)
            .orElseThrow(() -> new ServiceNotFoundException(
                "Service category not found: " + request.categoryId()));

        // Validate prices not empty
        if (request.prices() == null || request.prices().isEmpty()) {
            throw new IllegalArgumentException("Service must have at least one price");
        }

        // Create service
        ServiceCatalog service = serviceCatalogMapper.toEntity(request);
        service.setClinicId(clinicId);
        service.setStatus(ServiceStatus.ACTIVE);
        service.setCreatedAt(LocalDateTime.now());
        service.setUpdatedAt(LocalDateTime.now());

        ServiceCatalog saved = serviceCatalogRepository.save(service);

        // Create prices
        List<ServicePrice> prices = request.prices().stream()
            .map(priceInput -> {
                // Validate no overlap
                validateNoOverlap(clinicId, saved.getId(), priceInput.priceType(),
                    priceInput.effectiveFrom(), priceInput.effectiveTo());

                return ServicePrice.builder()
                    .clinicId(clinicId)
                    .serviceId(saved.getId())
                    .priceType(priceInput.priceType())
                    .amount(priceInput.amount())
                    .effectiveFrom(priceInput.effectiveFrom())
                    .effectiveTo(priceInput.effectiveTo())
                    .build();
            })
            .collect(Collectors.toList());

        servicePriceRepository.saveAll(prices);

        log.info("Service created successfully: {} with {} prices", saved.getId(), prices.size());

        return buildServiceResponse(saved, prices);
    }

    @Override
    @Transactional
    public ServiceResponse updateService(UUID clinicId, UUID id, UpdateServiceRequest request) {
        log.info("Updating service: {} for clinic: {}", id, clinicId);

        ServiceCatalog service = findServiceByIdAndClinicId(id, clinicId);

        // Update fields
        if (request.name() != null) {
            service.setName(request.name());
        }
        if (request.description() != null) {
            service.setDescription(request.description());
        }
        if (request.unit() != null) {
            service.setUnit(request.unit());
        }
        if (request.isControlled() != null) {
            service.setIsControlled(request.isControlled());
        }
        if (request.requiresDoctor() != null) {
            service.setRequiresDoctor(request.requiresDoctor());
        }
        if (request.status() != null) {
            service.setStatus(request.status());
        }

        service.setUpdatedAt(LocalDateTime.now());

        ServiceCatalog updated = serviceCatalogRepository.save(service);
        List<ServicePrice> prices = servicePriceRepository.findAllByServiceId(updated.getId());

        log.info("Service updated successfully: {}", updated.getId());

        return buildServiceResponse(updated, prices);
    }

    @Override
    @Transactional
    public ServiceResponse activateService(UUID clinicId, UUID id) {
        log.info("Activating service: {}", id);

        ServiceCatalog service = findServiceByIdAndClinicId(id, clinicId);
        service.setStatus(ServiceStatus.ACTIVE);
        service.setUpdatedAt(LocalDateTime.now());

        ServiceCatalog updated = serviceCatalogRepository.save(service);
        List<ServicePrice> prices = servicePriceRepository.findAllByServiceId(updated.getId());

        log.info("Service activated: {}", id);

        return buildServiceResponse(updated, prices);
    }

    @Override
    @Transactional
    public ServiceResponse deactivateService(UUID clinicId, UUID id) {
        log.info("Deactivating service: {}", id);

        ServiceCatalog service = findServiceByIdAndClinicId(id, clinicId);
        service.setStatus(ServiceStatus.INACTIVE);
        service.setUpdatedAt(LocalDateTime.now());

        ServiceCatalog updated = serviceCatalogRepository.save(service);
        List<ServicePrice> prices = servicePriceRepository.findAllByServiceId(updated.getId());

        log.info("Service deactivated: {}", id);

        return buildServiceResponse(updated, prices);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResponse getServiceById(UUID clinicId, UUID id) {
        log.debug("Getting service: {}", id);

        ServiceCatalog service = findServiceByIdAndClinicId(id, clinicId);
        List<ServicePrice> prices = servicePriceRepository.findAllByServiceId(service.getId());

        return buildServiceResponse(service, prices);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponse> getServicesByCategory(UUID clinicId, UUID categoryId) {
        log.debug("Getting services for category: {}", categoryId);

        List<ServiceCatalog> services = serviceCatalogRepository
            .findAllByClinicIdAndCategoryId(clinicId, categoryId);

        return services.stream()
            .map(service -> {
                List<ServicePrice> prices = servicePriceRepository.findAllByServiceId(service.getId());
                return buildServiceResponse(service, prices);
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceResponse> getAllActiveServices(UUID clinicId) {
        log.debug("Getting all active services for clinic: {}", clinicId);

        List<ServiceCatalog> services = serviceCatalogRepository.findAllActiveByClinicId(clinicId);

        return services.stream()
            .map(service -> {
                List<ServicePrice> prices = servicePriceRepository.findAllByServiceId(service.getId());
                return buildServiceResponse(service, prices);
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getAllCategories(UUID clinicId) {
        log.debug("Getting all categories for clinic: {}", clinicId);

        List<ServiceCategory> categories = serviceCategoryRepository.findAllByClinicId(clinicId);

        return categories.stream()
            .map(serviceCategoryMapper::toResponse)
            .collect(Collectors.toList());
    }

    /**
     * Helper method to find service with clinic scoping
     */
    private ServiceCatalog findServiceByIdAndClinicId(UUID id, UUID clinicId) {
        return serviceCatalogRepository.findByIdAndClinicId(id, clinicId)
            .orElseThrow(() -> new ServiceNotFoundException("Service not found: " + id));
    }

    /**
     * Validate no price overlap for same clinic/service/price_type
     */
    private void validateNoOverlap(UUID clinicId, UUID serviceId,
                                   com.hustle.clinic.modules.service.enums.PriceType priceType,
                                   LocalDate effectiveFrom, LocalDate effectiveTo) {
        LocalDate from = effectiveFrom != null ? effectiveFrom : LocalDate.of(1900, 1, 1);
        LocalDate to = effectiveTo != null ? effectiveTo : LocalDate.of(9999, 12, 31);

        List<ServicePrice> overlapping = servicePriceRepository.findOverlappingPrices(
            clinicId, serviceId, priceType, from, to);

        if (!overlapping.isEmpty()) {
            throw new PriceDateOverlapException(
                "Price dates overlap with existing price for service: " + serviceId);
        }
    }

    /**
     * Build complete service response with prices
     */
    private ServiceResponse buildServiceResponse(ServiceCatalog service, List<ServicePrice> prices) {
        List<ServicePriceResponse> priceResponses = prices.stream()
            .map(serviceCatalogMapper::toPriceResponse)
            .collect(Collectors.toList());

        ServiceResponse response = serviceCatalogMapper.toResponse(service);

        return new ServiceResponse(
            response.id(),
            response.clinicId(),
            response.categoryId(),
            response.code(),
            response.name(),
            response.description(),
            response.unit(),
            response.isControlled(),
            response.requiresDoctor(),
            response.status(),
            priceResponses,
            response.createdAt(),
            response.updatedAt()
        );
    }
}
