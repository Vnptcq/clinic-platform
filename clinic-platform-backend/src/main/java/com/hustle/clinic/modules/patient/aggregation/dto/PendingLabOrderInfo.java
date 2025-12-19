package com.hustle.clinic.modules.patient.aggregation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Simplified lab order information for active care view
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingLabOrderInfo {
    private UUID labOrderId;
    private LocalDateTime orderedDate;
    private String doctorName;
    private String status;
    private Integer itemCount;
    private String testSummary; // e.g., "Complete Blood Count, Lipid Panel"
    private Boolean urgent;
}
