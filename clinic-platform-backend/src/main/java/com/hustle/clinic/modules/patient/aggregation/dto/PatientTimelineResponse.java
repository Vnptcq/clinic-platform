package com.hustle.clinic.modules.patient.aggregation.dto;

import com.hustle.clinic.modules.patient.entity.PatientStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Complete patient timeline response.
 * Aggregates all patient events (appointments, medical records, lab orders, prescriptions, invoices, payments)
 * in chronological order.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientTimelineResponse {
    
    /**
     * Patient ID
     */
    private UUID patientId;
    
    /**
     * Patient's full name
     */
    private String patientName;
    
    /**
     * Medical record number
     */
    private String medicalRecordNumber;
    
    /**
     * Patient status: ACTIVE, INACTIVE, DECEASED
     */
    private PatientStatus status;
    
    /**
     * List of timeline items sorted by dateTime DESC
     */
    private List<PatientTimelineItemResponse> items;
}
