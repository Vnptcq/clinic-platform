package com.hustle.clinic.common.exception;

/**
 * Exception thrown when user doesn't have required role for an operation
 * HTTP Status: 403 Forbidden
 * 
 * Use when:
 * - User lacks specific role (e.g., DOCTOR, NURSE)
 * - Role-based access control violation
 * - User tries to perform action outside their role permissions
 */
public class RoleViolationException extends RuntimeException {
    
    public RoleViolationException(String message) {
        super(message);
    }
    
    public RoleViolationException(String message, Throwable cause) {
        super(message, cause);
    }
}
