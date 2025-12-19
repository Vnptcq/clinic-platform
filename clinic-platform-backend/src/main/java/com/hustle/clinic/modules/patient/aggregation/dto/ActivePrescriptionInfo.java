package com.hustle.clinic.modules.patient.aggregation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Simplified prescription information for active care view
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivePrescriptionInfo {
    private UUID prescriptionId;
    private LocalDateTime issuedDate;
    private String doctorName;
    private String status;
    private Integer itemCount;
    private String medicationSummary; // e.g., "Amoxicillin 500mg, Paracetamol 500mg"
}
