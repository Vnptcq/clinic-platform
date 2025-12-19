package com.hustle.clinic.modules.patient.aggregation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Visit summary based on an appointment.
 * Temporary solution until Visit entity is created in Phase 7.3.
 * Aggregates all data related to a single appointment visit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitSummaryResponse {
    
    /**
     * Appointment information
     */
    private UUID appointmentId;
    private LocalDateTime scheduledTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private String appointmentType;
    private String status;
    private String reason;
    private String doctorName;
    
    /**
     * Patient information
     */
    private UUID patientId;
    private String patientName;
    private String medicalRecordNumber;
    
    /**
     * Medical record summary
     */
    private UUID medicalRecordId;
    private String chiefComplaint;
    private String diagnosis;
    private String treatmentPlan;
    private String notes;
    
    /**
     * Lab orders created during this visit
     */
    private List<LabOrderSummary> labOrders;
    
    /**
     * Prescriptions issued during this visit
     */
    private List<PrescriptionSummary> prescriptions;
    
    /**
     * Invoice and payment information (excluded for non-billing roles)
     */
    private InvoiceSummary invoice;
    
    /**
     * Nested classes for detailed information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LabOrderSummary {
        private UUID labOrderId;
        private LocalDateTime orderedDate;
        private String status;
        private Integer itemCount;
        private String testSummary;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionSummary {
        private UUID prescriptionId;
        private LocalDateTime issuedDate;
        private String status;
        private Integer itemCount;
        private String medicationSummary;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvoiceSummary {
        private UUID invoiceId;
        private BigDecimal totalAmount;
        private BigDecimal paidAmount;
        private BigDecimal outstandingAmount;
        private String status;
        private LocalDateTime issuedDate;
        private List<PaymentInfo> payments;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentInfo {
        private UUID paymentId;
        private BigDecimal amount;
        private String paymentMethod;
        private LocalDateTime paymentDate;
        private String status;
    }
}
