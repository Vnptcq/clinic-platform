package com.hustle.clinic.common.exception;

/**
 * Exception thrown when user tries to access entity from different clinic
 * HTTP Status: 403 Forbidden
 * 
 * Use when:
 * - User tries to access entity that belongs to different clinic
 * - Multi-tenant isolation violation
 * - User's clinicId != entity's clinicId
 */
public class ClinicMismatchException extends RuntimeException {
    
    public ClinicMismatchException(String message) {
        super(message);
    }
    
    public ClinicMismatchException(String message, Throwable cause) {
        super(message, cause);
    }
}
