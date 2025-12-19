package com.hustle.clinic.modules.service.entity;

import com.hustle.clinic.common.entity.BaseEntity;
import com.hustle.clinic.modules.service.enums.PriceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * ServicePrice entity - Price history for services
 * 
 * CRITICAL RULES:
 * - No overlapping effective date ranges for same clinic/service/price_type
 * - Price lookup: clinic_id + service_id + price_type + current_date
 */
@Entity
@Table(name = "service_prices", indexes = {
    @Index(name = "idx_service_prices_clinic_id", columnList = "clinic_id"),
    @Index(name = "idx_service_prices_service_id", columnList = "service_id"),
    @Index(name = "idx_service_prices_price_type", columnList = "price_type"),
    @Index(name = "idx_service_prices_effective", columnList = "effective_from, effective_to")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ServicePrice extends BaseEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Service is required")
    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @NotNull(message = "Price type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "price_type", nullable = false, length = 30)
    private PriceType priceType;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    /**
     * Check if price is effective on a given date
     */
    public boolean isEffectiveOn(LocalDate date) {
        if (effectiveFrom != null && date.isBefore(effectiveFrom)) {
            return false;
        }
        if (effectiveTo != null && date.isAfter(effectiveTo)) {
            return false;
        }
        return true;
    }

    /**
     * Check if price is currently effective
     */
    public boolean isCurrentlyEffective() {
        return isEffectiveOn(LocalDate.now());
    }
}
