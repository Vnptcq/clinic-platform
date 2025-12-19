package com.hustle.clinic.modules.lab.enums;

/**
 * Individual lab test status
 */
public enum LabTestStatus {
    /**
     * Test ordered, waiting for sample
     */
    PENDING,
    
    /**
     * Sample collected, ready for processing
     */
    COLLECTED,
    
    /**
     * Test in progress
     */
    PROCESSING,
    
    /**
     * Test completed, result entered
     */
    COMPLETED
}
