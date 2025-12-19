package com.hustle.clinic.modules.billing.dto;

import java.math.BigDecimal;

/**
 * Calculation Result for invoice amounts
 * 
 * Used internally by InvoiceCalculationService
 * Contains all amount breakdowns before persisting to Invoice entity
 */
public record InvoiceCalculationResult(
    BigDecimal subtotal,
    BigDecimal tax,
    BigDecimal discount,
    BigDecimal insurance,
    BigDecimal total
) {
    /**
     * Validate calculation result
     * total = subtotal + tax - discount - insurance
     */
    public boolean isValid() {
        BigDecimal calculated = subtotal
            .add(tax)
            .subtract(discount)
            .subtract(insurance);
        return calculated.compareTo(total) == 0;
    }
}
