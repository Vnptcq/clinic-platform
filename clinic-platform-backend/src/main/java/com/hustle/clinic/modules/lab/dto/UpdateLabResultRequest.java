package com.hustle.clinic.modules.lab.dto;

import com.hustle.clinic.modules.lab.enums.LabResultType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request to update lab result (before verification)
 */
public record UpdateLabResultRequest(
    @NotNull(message = "Result type is required")
    LabResultType resultType,
    
    BigDecimal numericValue,
    
    String textValue,
    
    Boolean booleanValue,
    
    String unit,
    
    String referenceRange,
    
    Boolean abnormalFlag,
    
    String resultNotes
) {
}
