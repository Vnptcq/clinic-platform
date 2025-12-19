package com.hustle.clinic.modules.patient.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Request DTO for updating insurance information
 * All fields are optional for partial updates
 */
public record UpdateInsuranceRequest(
    @Size(min = 2, max = 200, message = "Provider name must be between 2 and 200 characters")
    String provider,
    
    @Size(min = 2, max = 100, message = "Policy number must be between 2 and 100 characters")
    String policyNumber,
    
    LocalDate expiryDate,
    
    @Min(value = 0, message = "Coverage percentage must be at least 0")
    @Max(value = 100, message = "Coverage percentage must not exceed 100")
    Integer coveragePercentage,
    
    @DecimalMin(value = "0.0", message = "Maximum coverage amount must be positive")
    Double maxCoverageAmount,
    
    Boolean isPrimary,
    
    String notes
) {}
