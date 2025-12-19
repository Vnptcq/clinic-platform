package com.hustle.clinic.modules.lab.exception;

/**
 * Exception thrown when lab order item is not found
 */
public class LabOrderItemNotFoundException extends RuntimeException {
    public LabOrderItemNotFoundException(String message) {
        super(message);
    }
}
