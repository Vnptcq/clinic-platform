package com.hustle.clinic.modules.service.service;

import com.hustle.clinic.modules.service.dto.*;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Service Catalog operations
 */
public interface ServiceCatalogService {

    /**
     * Create a new service category
     */
    ServiceCategoryResponse createCategory(UUID clinicId, CreateServiceCategoryRequest request);

    /**
     * Create a new service in catalog with prices
     */
    ServiceResponse createService(UUID clinicId, CreateServiceRequest request);

    /**
     * Update an existing service
     */
    ServiceResponse updateService(UUID clinicId, UUID id, UpdateServiceRequest request);

    /**
     * Activate a service
     */
    ServiceResponse activateService(UUID clinicId, UUID id);

    /**
     * Deactivate a service
     */
    ServiceResponse deactivateService(UUID clinicId, UUID id);

    /**
     * Get service by ID
     */
    ServiceResponse getServiceById(UUID clinicId, UUID id);

    /**
     * Get all services by category
     */
    List<ServiceResponse> getServicesByCategory(UUID clinicId, UUID categoryId);

    /**
     * Get all active services
     */
    List<ServiceResponse> getAllActiveServices(UUID clinicId);

    /**
     * Get all categories
     */
    List<ServiceCategoryResponse> getAllCategories(UUID clinicId);
}
