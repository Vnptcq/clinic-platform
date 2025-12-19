package com.hustle.clinic.modules.billing.enums;

/**
 * Payment Method
 * 
 * Supported payment methods for invoice settlement
 * 
 * CASH: Cash payment
 * BANK_TRANSFER: Bank wire transfer
 * POS: Point of Sale (credit/debit card)
 * E_WALLET: Digital wallet (e.g., Momo, ZaloPay, PayPal)
 * INSURANCE: Insurance coverage (Phase 5.3)
 */
public enum PaymentMethod {
    /**
     * CASH: Physical cash payment
     * - Most common in clinics
     * - Immediate settlement
     */
    CASH,

    /**
     * BANK_TRANSFER: Bank wire transfer
     * - Requires verification
     * - May have transaction reference
     */
    BANK_TRANSFER,

    /**
     * POS: Point of Sale terminal
     * - Credit/debit card
     * - Immediate authorization
     */
    POS,

    /**
     * E_WALLET: Digital wallet payment
     * - Momo, ZaloPay, PayPal, etc.
     * - Electronic transaction
     */
    E_WALLET,

    /**
     * INSURANCE: Insurance claim payment
     * - Used in Phase 5.3
     * - Requires insurance verification
     */
    INSURANCE;

    /**
     * Check if method requires external verification
     */
    public boolean requiresVerification() {
        return this == BANK_TRANSFER || this == INSURANCE;
    }

    /**
     * Check if method is immediate settlement
     */
    public boolean isImmediateSettlement() {
        return this == CASH || this == POS || this == E_WALLET;
    }
}
