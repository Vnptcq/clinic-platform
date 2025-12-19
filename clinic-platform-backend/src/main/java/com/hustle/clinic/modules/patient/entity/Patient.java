package com.hustle.clinic.modules.patient.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Represents a patient in the clinic system.
 * Patients are medical entities and are NOT users.
 * They may exist without a user account.
 * Relationship with User is via UserPatient (N-N).
 */
@Entity
@Table(name = "patients",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_patient_mrn_clinic", columnNames = {"medical_record_number", "clinic_id"})
    },
    indexes = {
        @Index(name = "idx_patient_clinic", columnList = "clinic_id"),
        @Index(name = "idx_patient_mrn", columnList = "medical_record_number"),
        @Index(name = "idx_patient_name", columnList = "full_name"),
        @Index(name = "idx_patient_phone", columnList = "phone")
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Patient extends AuditableEntity {

    /**
     * Reference to the clinic this patient belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    /**
     * Medical Record Number - unique per clinic
     * Format: BN-<CLINIC_CODE>-000001
     * Generated in service layer, NOT by database
     */
    @Column(name = "medical_record_number", nullable = false, length = 50)
    private String medicalRecordNumber;

    /**
     * Patient's full name
     */
    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    /**
     * Date of birth
     */
    @Column(name = "dob")
    private LocalDate dob;

    /**
     * Gender: MALE, FEMALE, OTHER
     */
    @Column(length = 10)
    private String gender;

    /**
     * Blood type: A, B, AB, O with Rh factor
     */
    @Column(name = "blood_type", length = 10)
    private String bloodType;

    /**
     * Height in centimeters
     */
    @Column
    private Double height;

    /**
     * Weight in kilograms
     */
    @Column
    private Double weight;

    /**
     * Phone number for contact
     */
    @Column(length = 20)
    private String phone;

    /**
     * Email address
     */
    @Column(length = 100)
    private String email;

    /**
     * Physical address
     */
    @Column(length = 500)
    private String address;

    /**
     * Chronic diseases (comma-separated or JSON)
     */
    @Column(name = "chronic_diseases", columnDefinition = "TEXT")
    private String chronicDiseases;

    /**
     * Known allergies
     */
    @Column(name = "allergies_text", columnDefinition = "TEXT")
    private String allergiesText;

    /**
     * Emergency contact person name
     */
    @Column(name = "emergency_contact_name", length = 200)
    private String emergencyContactName;

    /**
     * Emergency contact phone number
     */
    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    /**
     * Additional notes about the patient
     */
    @Column(columnDefinition = "TEXT")
    private String notes;

    /**
     * Patient status: ACTIVE, INACTIVE, DECEASED
     * Default: ACTIVE
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PatientStatus status;
}
