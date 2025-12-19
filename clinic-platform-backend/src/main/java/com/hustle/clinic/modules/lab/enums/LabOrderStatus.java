package com.hustle.clinic.modules.lab.enums;

/**
 * Lab Order Status - Strict workflow enforcement
 * 
 * Flow: CREATED → COLLECTED → PROCESSING → COMPLETED → VERIFIED
 * 
 * VERIFIED is FINAL - no further modifications allowed
 */
public enum LabOrderStatus {
    /**
     * Lab order created by doctor
     */
    CREATED,
    
    /**
     * Sample collected from patient
     */
    COLLECTED,
    
    /**
     * Lab technician processing tests
     */
    PROCESSING,
    
    /**
     * All tests completed, results entered
     */
    COMPLETED,
    
    /**
     * Doctor verified results - FINAL, IMMUTABLE
     */
    VERIFIED
}
