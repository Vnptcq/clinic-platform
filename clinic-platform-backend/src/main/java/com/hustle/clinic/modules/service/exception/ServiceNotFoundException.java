package com.hustle.clinic.modules.service.exception;

import com.hustle.clinic.common.exception.ResourceNotFoundException;

/**
 * Exception thrown when service catalog is not found
 */
public class ServiceNotFoundException extends ResourceNotFoundException {
    public ServiceNotFoundException(String message) {
        super(message);
    }
}
