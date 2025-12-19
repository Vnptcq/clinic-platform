package com.hustle.clinic.modules.lab.enums;

/**
 * Type of lab result value
 */
public enum LabResultType {
    /**
     * Numeric result with unit (e.g., WBC count, glucose level)
     */
    NUMERIC,
    
    /**
     * Text-based result (e.g., microscopy findings, culture results)
     */
    TEXT,
    
    /**
     * Boolean result (e.g., positive/negative, present/absent)
     */
    BOOLEAN
}
