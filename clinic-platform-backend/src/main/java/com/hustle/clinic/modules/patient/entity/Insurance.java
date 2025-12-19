package com.hustle.clinic.modules.patient.entity;

import com.hustle.clinic.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Represents an insurance policy for a patient.
 * A patient can have multiple insurance policies.
 */
@Entity
@Table(name = "insurances",
    indexes = {
        @Index(name = "idx_insurance_patient", columnList = "patient_id"),
        @Index(name = "idx_insurance_policy", columnList = "policy_number")
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Insurance extends BaseEntity {

    /**
     * Patient who owns this insurance
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    /**
     * Insurance provider/company name
     */
    @Column(nullable = false, length = 200)
    private String provider;

    /**
     * Policy number
     */
    @Column(name = "policy_number", nullable = false, length = 100)
    private String policyNumber;

    /**
     * Policy expiry date
     */
    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    /**
     * Coverage percentage (0-100)
     */
    @Column(name = "coverage_percentage")
    private Integer coveragePercentage;

    /**
     * Maximum coverage amount
     */
    @Column(name = "max_coverage_amount")
    private Double maxCoverageAmount;

    /**
     * Whether this is the primary insurance
     */
    @Column(name = "is_primary")
    private Boolean isPrimary;

    /**
     * Additional notes about the insurance
     */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /**
     * Check if insurance is valid/active
     */
    public boolean isValid() {
        if (expiryDate == null) {
            return true; // No expiry date means indefinite coverage
        }
        return !expiryDate.isBefore(LocalDate.now());
    }
}
