package com.hustle.clinic.modules.service.exception;

import com.hustle.clinic.common.exception.ResourceNotFoundException;

/**
 * Exception thrown when service price is not found for given criteria
 */
public class ServicePriceNotFoundException extends ResourceNotFoundException {
    public ServicePriceNotFoundException(String message) {
        super(message);
    }
}
