package com.hustle.clinic.modules.patient.aggregation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a single item in the patient timeline.
 * Can be an appointment, medical record, lab order, prescription, etc.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientTimelineItemResponse {
    
    /**
     * Type of timeline item
     */
    private TimelineItemType type;
    
    /**
     * Reference ID to the original entity
     */
    private UUID refId;
    
    /**
     * Date and time of the event
     */
    private LocalDateTime dateTime;
    
    /**
     * Human-readable title
     * e.g., "Appointment with Dr. Smith", "Lab Result: Blood Test", "Prescription: Amoxicillin"
     */
    private String title;
    
    /**
     * Brief summary of the item
     * e.g., "Checkup completed", "Lab result verified", "Payment received"
     */
    private String summary;
    
    /**
     * Status of the item
     * e.g., "COMPLETED", "PENDING", "CANCELLED"
     */
    private String status;
    
    /**
     * Additional metadata specific to the item type
     * Flexible structure to accommodate different data requirements
     */
    private Map<String, Object> metadata;
}
