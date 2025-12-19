package com.hustle.clinic.modules.billing.mapper;

import org.mapstruct.Mapper;

import com.hustle.clinic.modules.billing.dto.PaymentResponse;
import com.hustle.clinic.modules.billing.dto.PaymentSummaryResponse;
import com.hustle.clinic.modules.billing.entity.Payment;

/**
 * MapStruct mapper for Payment entity
 * 
 * Maps Payment entity to response DTOs:
 * - PaymentResponse: Full payment details with audit trail
 * - PaymentSummaryResponse: Lightweight summary for lists
 */
@Mapper(componentModel = "spring")
public interface PaymentMapper {

    /**
     * Map Payment entity to full response DTO
     * 
     * Includes all fields:
     * - Payment identity (id, reference)
     * - Financial details (amount, method, status)
     * - Timestamps (created, updated, paid)
     * - Audit trail (receivedBy, failureReason, notes)
     */
    PaymentResponse toResponse(Payment payment);

    /**
     * Map Payment entity to summary response DTO
     * 
     * Includes only essential fields:
     * - id, paymentReference
     * - method, status
     * - amount, paidAt
     */
    PaymentSummaryResponse toSummaryResponse(Payment payment);
}
