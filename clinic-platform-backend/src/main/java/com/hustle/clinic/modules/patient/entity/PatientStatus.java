package com.hustle.clinic.modules.patient.entity;

/**
 * Enum representing the status of a patient in the clinic system.
 */
public enum PatientStatus {
    /**
     * Patient is active and can receive medical care
     */
    ACTIVE,
    
    /**
     * Patient is inactive (e.g., moved away, no longer using the clinic)
     * Read-only access to historical data
     */
    INACTIVE,
    
    /**
     * Patient is deceased
     * Cannot create new appointments or services
     * Read-only access to historical data
     */
    DECEASED
}
