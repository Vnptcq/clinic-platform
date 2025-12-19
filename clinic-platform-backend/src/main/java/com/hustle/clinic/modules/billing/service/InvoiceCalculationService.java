package com.hustle.clinic.modules.billing.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;

import com.hustle.clinic.modules.billing.dto.InvoiceCalculationResult;
import com.hustle.clinic.modules.billing.entity.InvoiceItem;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Invoice Calculation Service - Phase 5.1
 * 
 * CRITICAL RESPONSIBILITIES:
 * 1. Calculate subtotal from invoice items
 * 2. Calculate tax (configurable, default 0%)
 * 3. Calculate discount (manual, default 0)
 * 4. Calculate insurance (Phase 5.2, default 0)
 * 5. Calculate total: subtotal + tax - discount - insurance
 * 
 * RULES:
 * - All calculations use BigDecimal for precision
 * - Rounding to 2 decimal places
 * - Tax rate configurable (SystemSetting in Phase 5.3)
 * - Discount manual (Phase 5.2+)
 * - Insurance Phase 5.2+
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceCalculationService {

    /**
     * Default tax rate (0% for Phase 5.1)
     * TODO: Make configurable via SystemSetting in Phase 5.3
     */
    private static final BigDecimal DEFAULT_TAX_RATE = BigDecimal.ZERO;

    /**
     * Calculate invoice amounts from items
     * 
     * @param items - List of invoice items
     * @return InvoiceCalculationResult with all amounts
     */
    public InvoiceCalculationResult calculateInvoice(List<InvoiceItem> items) {
        return calculateInvoice(items, DEFAULT_TAX_RATE, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /**
     * Calculate invoice amounts with custom tax rate
     * 
     * @param items - List of invoice items
     * @param taxRate - Tax rate (0.10 = 10%)
     * @return InvoiceCalculationResult with all amounts
     */
    public InvoiceCalculationResult calculateInvoice(List<InvoiceItem> items, BigDecimal taxRate) {
        return calculateInvoice(items, taxRate, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /**
     * Calculate invoice amounts with all parameters
     * 
     * @param items - List of invoice items
     * @param taxRate - Tax rate (0.10 = 10%)
     * @param discountAmount - Manual discount amount
     * @param insuranceAmount - Insurance covered amount
     * @return InvoiceCalculationResult with all amounts
     */
    public InvoiceCalculationResult calculateInvoice(List<InvoiceItem> items,
                                                    BigDecimal taxRate,
                                                    BigDecimal discountAmount,
                                                    BigDecimal insuranceAmount) {
        log.debug("Calculating invoice for {} items, taxRate: {}, discount: {}, insurance: {}",
            items.size(), taxRate, discountAmount, insuranceAmount);

        // 1. Calculate subtotal (sum of all item amounts)
        BigDecimal subtotal = calculateSubtotal(items);

        // 2. Calculate tax
        BigDecimal tax = calculateTax(subtotal, taxRate);

        // 3. Discount (provided as parameter)
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;

        // 4. Insurance (provided as parameter)
        BigDecimal insurance = insuranceAmount != null ? insuranceAmount : BigDecimal.ZERO;

        // 5. Calculate total
        BigDecimal total = calculateTotal(subtotal, tax, discount, insurance);

        log.debug("Calculation result: subtotal={}, tax={}, discount={}, insurance={}, total={}",
            subtotal, tax, discount, insurance, total);

        return new InvoiceCalculationResult(subtotal, tax, discount, insurance, total);
    }

    /**
     * Calculate subtotal from invoice items
     * subtotal = SUM(item.amount)
     */
    public BigDecimal calculateSubtotal(List<InvoiceItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return items.stream()
            .map(InvoiceItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate tax amount
     * tax = subtotal * taxRate
     * 
     * @param subtotal - Subtotal amount
     * @param taxRate - Tax rate (0.10 = 10%)
     * @return Tax amount
     */
    public BigDecimal calculateTax(BigDecimal subtotal, BigDecimal taxRate) {
        if (subtotal == null || taxRate == null) {
            return BigDecimal.ZERO;
        }

        return subtotal
            .multiply(taxRate)
            .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate total amount
     * total = subtotal + tax - discount - insurance
     */
    public BigDecimal calculateTotal(BigDecimal subtotal,
                                    BigDecimal tax,
                                    BigDecimal discount,
                                    BigDecimal insurance) {
        BigDecimal total = subtotal
            .add(tax != null ? tax : BigDecimal.ZERO)
            .subtract(discount != null ? discount : BigDecimal.ZERO)
            .subtract(insurance != null ? insurance : BigDecimal.ZERO);

        // Ensure total is not negative
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Calculated total is negative: {}. Setting to ZERO.", total);
            return BigDecimal.ZERO;
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Recalculate invoice totals
     * Used when invoice items are updated
     */
    public InvoiceCalculationResult recalculate(List<InvoiceItem> items,
                                               BigDecimal currentTaxAmount,
                                               BigDecimal currentDiscountAmount,
                                               BigDecimal currentInsuranceAmount) {
        // Recalculate subtotal from items
        BigDecimal subtotal = calculateSubtotal(items);

        // Keep existing tax, discount, insurance amounts (snapshots)
        BigDecimal tax = currentTaxAmount != null ? currentTaxAmount : BigDecimal.ZERO;
        BigDecimal discount = currentDiscountAmount != null ? currentDiscountAmount : BigDecimal.ZERO;
        BigDecimal insurance = currentInsuranceAmount != null ? currentInsuranceAmount : BigDecimal.ZERO;

        // Recalculate total
        BigDecimal total = calculateTotal(subtotal, tax, discount, insurance);

        return new InvoiceCalculationResult(subtotal, tax, discount, insurance, total);
    }

    /**
     * Validate calculation result
     */
    public boolean validateCalculation(InvoiceCalculationResult result) {
        if (result == null) {
            return false;
        }

        // Verify formula: total = subtotal + tax - discount - insurance
        BigDecimal expectedTotal = result.subtotal()
            .add(result.tax())
            .subtract(result.discount())
            .subtract(result.insurance())
            .setScale(2, RoundingMode.HALF_UP);

        boolean valid = expectedTotal.compareTo(result.total()) == 0;

        if (!valid) {
            log.error("Calculation validation failed! Expected: {}, Actual: {}",
                expectedTotal, result.total());
        }

        return valid;
    }
}
