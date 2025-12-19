package com.hustle.clinic.modules.service.exception;

import com.hustle.clinic.common.exception.BusinessException;

/**
 * Exception thrown when non-doctor tries to prescribe controlled service
 */
public class UnauthorizedServiceAccessException extends BusinessException {
    public UnauthorizedServiceAccessException(String message) {
        super("UNAUTHORIZED_SERVICE_ACCESS", message);
    }
}
