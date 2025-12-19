package com.hustle.clinic.modules.medical.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * MedicalRecord entity - Core EMR/EHR record
 * 
 * CRITICAL RULES:
 * - Editable ONLY when is_finalized = false
 * - Once finalized: NO updates, NO deletes, NO modifications
 * - record_hash generated on finalization for tamper-proof integrity
 * - Must belong to COMPLETED appointment
 * 
 * Legal Requirements:
 * - Hash verification on every read of finalized records
 * - Immutable after finalization
 * - Audit trail for all finalize actions
 */
@Entity
@Table(name = "medical_records", indexes = {
    @Index(name = "idx_medical_records_clinic_id", columnList = "clinic_id"),
    @Index(name = "idx_medical_records_patient_id", columnList = "patient_id"),
    @Index(name = "idx_medical_records_doctor_id", columnList = "doctor_id"),
    @Index(name = "idx_medical_records_appointment_id", columnList = "appointment_id"),
    @Index(name = "idx_medical_records_is_finalized", columnList = "is_finalized")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecord extends AuditableEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Patient is required")
    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @NotNull(message = "Doctor is required")
    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @NotNull(message = "Appointment is required")
    @Column(name = "appointment_id", nullable = false, unique = true)
    private UUID appointmentId;

    @NotBlank(message = "Chief complaint is required")
    @Column(name = "chief_complaint", nullable = false, columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "icd10_main", length = 20)
    private String icd10Main;

    @Column(name = "icd10_sub", length = 500)
    private String icd10Sub;

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "treatment_plan", columnDefinition = "TEXT")
    private String treatmentPlan;

    /**
     * Vital signs stored as JSON
     * Example: {"temperature": 36.5, "blood_pressure": "120/80", "heart_rate": 72}
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "vital_signs_json", columnDefinition = "jsonb")
    private Map<String, Object> vitalSignsJson;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @NotNull(message = "Finalized status is required")
    @Column(name = "is_finalized", nullable = false)
    @Builder.Default
    private Boolean isFinalized = false;

    /**
     * SHA-256 hash of critical fields for tamper-proof integrity
     * Generated automatically when record is finalized
     * Format: lowercase hex string (64 characters)
     */
    @Column(name = "record_hash", length = 64)
    private String recordHash;

    @Column(name = "finalized_at")
    private java.time.LocalDateTime finalizedAt;

    @Column(name = "finalized_by")
    private UUID finalizedBy;

    /**
     * Check if this medical record can be modified
     * 
     * @return true if record is in DRAFT state (not finalized)
     */
    public boolean isModifiable() {
        return !isFinalized;
    }

    /**
     * Check if record is ready for finalization
     * Required fields: icd10_main, diagnosis, treatment_plan
     * 
     * @return true if all required fields are present
     */
    public boolean isReadyForFinalization() {
        return icd10Main != null && !icd10Main.isBlank() &&
               diagnosis != null && !diagnosis.isBlank() &&
               treatmentPlan != null && !treatmentPlan.isBlank();
    }

    /**
     * Mark record as finalized
     * Should only be called by service layer after hash generation
     * 
     * @param userId User who finalized the record
     * @param hash SHA-256 hash of record content
     */
    public void finalize(UUID userId, String hash) {
        this.isFinalized = true;
        this.finalizedAt = java.time.LocalDateTime.now();
        this.finalizedBy = userId;
        this.recordHash = hash;
    }
}
