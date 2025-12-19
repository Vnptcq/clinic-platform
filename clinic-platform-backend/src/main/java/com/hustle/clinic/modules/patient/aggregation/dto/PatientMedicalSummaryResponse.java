package com.hustle.clinic.modules.patient.aggregation.dto;

import com.hustle.clinic.modules.patient.entity.PatientStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Patient medical summary for quick overview before consultation.
 * Excludes billing information - focused on clinical data only.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicalSummaryResponse {
    
    /**
     * Patient basic information
     */
    private UUID patientId;
    private String patientName;
    private String medicalRecordNumber;
    private PatientStatus status;
    private LocalDate dob;
    private String gender;
    private String bloodType;
    
    /**
     * Clinical information
     */
    private String chronicDiseases;
    private String allergies;
    
    /**
     * Last visit information
     */
    private LocalDateTime lastVisitDate;
    private String lastDoctorName;
    private String lastDiagnosis;
    
    /**
     * Active care indicators
     */
    private Integer activePrescriptionsCount;
    private Integer pendingLabOrdersCount;
    private Integer upcomingAppointmentsCount;
}
