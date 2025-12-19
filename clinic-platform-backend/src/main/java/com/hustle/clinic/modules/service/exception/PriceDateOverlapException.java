package com.hustle.clinic.modules.service.exception;

import com.hustle.clinic.common.exception.BusinessException;

/**
 * Exception thrown when service price dates overlap
 */
public class PriceDateOverlapException extends BusinessException {
    public PriceDateOverlapException(String message) {
        super("PRICE_DATE_OVERLAP", message);
    }
}
