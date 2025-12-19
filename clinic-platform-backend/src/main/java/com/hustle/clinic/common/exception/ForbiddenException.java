package com.hustle.clinic.common.exception;

/**
 * Exception thrown when user is authenticated but lacks required permissions
 * HTTP Status: 403 Forbidden
 * 
 * Use when:
 * - User is authenticated
 * - User tries to access resource they don't have permission for
 * - Generic permission denial
 */
public class ForbiddenException extends RuntimeException {
    
    public ForbiddenException(String message) {
        super(message);
    }
    
    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}
