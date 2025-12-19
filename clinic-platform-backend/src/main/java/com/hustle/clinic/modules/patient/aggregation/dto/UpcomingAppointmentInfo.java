package com.hustle.clinic.modules.patient.aggregation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Simplified appointment information for active care view
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingAppointmentInfo {
    private UUID appointmentId;
    private LocalDateTime scheduledTime;
    private String doctorName;
    private String appointmentType;
    private String status;
    private String reason;
    private Boolean isFollowUp;
}
