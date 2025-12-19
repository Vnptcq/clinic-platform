package com.hustle.clinic.modules.patient.aggregation.dto;

/**
 * Enum representing different types of timeline items in a patient's medical history.
 * Used for patient timeline aggregation API.
 */
public enum TimelineItemType {
    /**
     * Appointment event
     */
    APPOINTMENT,
    
    /**
     * Medical record creation/update
     */
    MEDICAL_RECORD,
    
    /**
     * Lab order created
     */
    LAB_ORDER,
    
    /**
     * Lab result entered/verified
     */
    LAB_RESULT,
    
    /**
     * Prescription issued
     */
    PRESCRIPTION,
    
    /**
     * Invoice created
     */
    INVOICE,
    
    /**
     * Payment received
     */
    PAYMENT
}
