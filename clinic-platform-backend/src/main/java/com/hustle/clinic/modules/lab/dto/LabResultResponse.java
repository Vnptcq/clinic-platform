package com.hustle.clinic.modules.lab.dto;

import com.hustle.clinic.modules.lab.enums.LabResultType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Lab result response DTO
 */
public record LabResultResponse(
    UUID id,
    UUID labOrderItemId,
    LabResultType resultType,
    BigDecimal numericValue,
    String textValue,
    Boolean booleanValue,
    String unit,
    String referenceRange,
    Boolean abnormalFlag,
    String resultNotes,
    String formattedResult,
    UUID enteredBy,
    LocalDateTime enteredAt,
    UUID verifiedBy,
    LocalDateTime verifiedAt,
    Boolean isVerified,
    LocalDateTime createdAt
) {
}
