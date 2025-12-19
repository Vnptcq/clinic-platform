package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when service is not a LAB type
 */
public class InvalidLabServiceException extends RuntimeException {
    public InvalidLabServiceException(String message) {
        super(message);
    }
}
