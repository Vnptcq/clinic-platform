package com.hustle.clinic.modules.patient.aggregation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Active care view response showing what's currently ongoing for a patient.
 * Includes active prescriptions, pending lab orders, and upcoming appointments.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientActiveCareResponse {
    
    /**
     * Patient basic info
     */
    private UUID patientId;
    private String patientName;
    private String medicalRecordNumber;
    
    /**
     * Active prescriptions (ISSUED or PARTIALLY_DISPENSED)
     */
    private List<ActivePrescriptionInfo> activePrescriptions;
    
    /**
     * Pending lab orders (ORDERED, SAMPLE_COLLECTED, PROCESSING)
     */
    private List<PendingLabOrderInfo> pendingLabOrders;
    
    /**
     * Upcoming appointments (SCHEDULED, CHECKED_IN)
     */
    private List<UpcomingAppointmentInfo> upcomingAppointments;
    
    /**
     * Follow-up appointments
     */
    private List<UpcomingAppointmentInfo> followUpAppointments;
}
