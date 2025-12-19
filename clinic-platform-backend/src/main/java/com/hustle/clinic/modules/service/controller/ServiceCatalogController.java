package com.hustle.clinic.modules.service.controller;

import com.hustle.clinic.modules.service.dto.*;
import com.hustle.clinic.modules.service.service.ServiceCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for service catalog management
 * Handles categories, services, and pricing operations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
@Tag(name = "Service Catalog", description = "Service catalog and pricing management APIs")
public class ServiceCatalogController {

    private final ServiceCatalogService serviceCatalogService;

    @PostMapping("/categories")
    @Operation(summary = "Create service category")
    public ResponseEntity<ServiceCategoryResponse> createCategory(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Valid @RequestBody CreateServiceCategoryRequest request) {
        
        log.info("POST /api/v1/services/categories - clinic: {}", clinicId);
        ServiceCategoryResponse response = serviceCatalogService.createCategory(clinicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all categories")
    public ResponseEntity<List<ServiceCategoryResponse>> getAllCategories(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId) {
        
        log.info("GET /api/v1/services/categories - clinic: {}", clinicId);
        List<ServiceCategoryResponse> response = serviceCatalogService.getAllCategories(clinicId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create service with prices")
    public ResponseEntity<ServiceResponse> createService(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Valid @RequestBody CreateServiceRequest request) {
        
        log.info("POST /api/v1/services - clinic: {}, code: {}", clinicId, request.code());
        ServiceResponse response = serviceCatalogService.createService(clinicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update service")
    public ResponseEntity<ServiceResponse> updateService(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Service ID", required = true)
        @PathVariable UUID id,
        @Valid @RequestBody UpdateServiceRequest request) {
        
        log.info("PUT /api/v1/services/{} - clinic: {}", id, clinicId);
        ServiceResponse response = serviceCatalogService.updateService(clinicId, id, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate service")
    public ResponseEntity<ServiceResponse> activateService(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Service ID", required = true)
        @PathVariable UUID id) {
        
        log.info("POST /api/v1/services/{}/activate - clinic: {}", id, clinicId);
        ServiceResponse response = serviceCatalogService.activateService(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate service")
    public ResponseEntity<ServiceResponse> deactivateService(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Service ID", required = true)
        @PathVariable UUID id) {
        
        log.info("POST /api/v1/services/{}/deactivate - clinic: {}", id, clinicId);
        ServiceResponse response = serviceCatalogService.deactivateService(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get service by ID")
    public ResponseEntity<ServiceResponse> getServiceById(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Service ID", required = true)
        @PathVariable UUID id) {
        
        log.debug("GET /api/v1/services/{} - clinic: {}", id, clinicId);
        ServiceResponse response = serviceCatalogService.getServiceById(clinicId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get services by category")
    public ResponseEntity<List<ServiceResponse>> getServicesByCategory(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Parameter(description = "Category ID", required = true)
        @PathVariable UUID categoryId) {
        
        log.debug("GET /api/v1/services/category/{} - clinic: {}", categoryId, clinicId);
        List<ServiceResponse> response = serviceCatalogService
            .getServicesByCategory(clinicId, categoryId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active services")
    public ResponseEntity<List<ServiceResponse>> getAllActiveServices(
        @Parameter(description = "Clinic ID", required = true)
        @RequestHeader("X-Clinic-Id") UUID clinicId) {
        
        log.debug("GET /api/v1/services/active - clinic: {}", clinicId);
        List<ServiceResponse> response = serviceCatalogService.getAllActiveServices(clinicId);
        return ResponseEntity.ok(response);
    }
}
