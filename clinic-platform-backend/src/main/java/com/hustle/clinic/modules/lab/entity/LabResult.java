package com.hustle.clinic.modules.lab.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.lab.enums.LabResultType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * LabResult - Actual test result for a LabOrderItem
 * 
 * Stores test results in multiple formats:
 * - NUMERIC: numeric_value + unit (e.g., 150 mg/dL)
 * - TEXT: text_value (e.g., "No bacteria seen")
 * - BOOLEAN: boolean_value (e.g., true = positive)
 * 
 * CRITICAL RULES:
 * - Result can only be entered ONCE per LabOrderItem
 * - Result is EDITABLE before verification
 * - Result is IMMUTABLE after verification
 * - entered_by: Lab Technician ID
 * - verified_by: Doctor ID (REQUIRED for verification)
 * 
 * WORKFLOW:
 * 1. Lab Technician enters result
 * 2. Doctor reviews and verifies
 * 3. After verification → IMMUTABLE
 * 
 * ABNORMAL FLAG:
 * - Set when numeric_value is outside reference_range
 * - Alerts doctor to review carefully
 */
@Entity
@Table(name = "lab_results", indexes = {
    @Index(name = "idx_lab_results_item", columnList = "lab_order_item_id"),
    @Index(name = "idx_lab_results_abnormal", columnList = "abnormal_flag"),
    @Index(name = "idx_lab_results_verified", columnList = "verified_by")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class LabResult extends AuditableEntity {

    @NotNull(message = "Lab order item is required")
    @Column(name = "lab_order_item_id", nullable = false)
    private UUID labOrderItemId;

    @NotNull(message = "Result type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "result_type", nullable = false, length = 20)
    private LabResultType resultType;

    @Column(name = "numeric_value", precision = 12, scale = 4)
    private BigDecimal numericValue;

    @Column(name = "text_value", columnDefinition = "TEXT")
    private String textValue;

    @Column(name = "boolean_value")
    private Boolean booleanValue;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "reference_range", length = 100)
    private String referenceRange;

    @Column(name = "abnormal_flag")
    @Builder.Default
    private Boolean abnormalFlag = false;

    @Column(name = "result_notes", columnDefinition = "TEXT")
    private String resultNotes;

    @NotNull(message = "Entered by is required")
    @Column(name = "entered_by", nullable = false)
    private UUID enteredBy;

    @NotNull(message = "Entered at is required")
    @Column(name = "entered_at", nullable = false)
    private LocalDateTime enteredAt;

    @Column(name = "verified_by")
    private UUID verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    /**
     * Check if result is verified (immutable)
     */
    public boolean isVerified() {
        return verifiedBy != null && verifiedAt != null;
    }

    /**
     * Check if result can be modified
     */
    public boolean isModifiable() {
        return !isVerified();
    }

    /**
     * Get the actual result value based on result type
     */
    public String getFormattedResult() {
        return switch (resultType) {
            case NUMERIC -> numericValue + (unit != null ? " " + unit : "");
            case TEXT -> textValue != null ? textValue : "";
            case BOOLEAN -> booleanValue != null ? 
                (booleanValue ? "Positive" : "Negative") : "Unknown";
        };
    }
}
