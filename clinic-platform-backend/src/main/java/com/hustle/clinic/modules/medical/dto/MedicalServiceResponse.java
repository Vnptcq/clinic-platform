package com.hustle.clinic.modules.medical.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for medical service response
 * 
 * Phase 4.2: Now includes service catalog reference and price breakdown
 */
public record MedicalServiceResponse(
    UUID id,
    UUID medicalRecordId,
    UUID serviceId,
    UUID serviceCatalogId,
    UUID performerId,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice,
    String notes,
    LocalDateTime createdAt
) {
}
