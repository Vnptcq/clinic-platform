package com.hustle.clinic.modules.service.exception;

import com.hustle.clinic.common.exception.BusinessException;

/**
 * Exception thrown when trying to use an inactive service
 */
public class ServiceNotActiveException extends BusinessException {
    public ServiceNotActiveException(String message) {
        super("SERVICE_NOT_ACTIVE", message);
    }
}
