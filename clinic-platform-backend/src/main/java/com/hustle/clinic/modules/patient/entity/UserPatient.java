package com.hustle.clinic.modules.patient.entity;

import com.hustle.clinic.modules.auth.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Junction entity linking User to Patient (N-N relationship).
 * Represents the relationship between a user account and a patient record.
 * Examples: SELF (user is the patient), PARENT, CHILD, SPOUSE, GUARDIAN
 */
@Entity
@Table(name = "user_patients",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_patient", columnNames = {"user_id", "patient_id"})
    },
    indexes = {
        @Index(name = "idx_user_patient_user", columnList = "user_id"),
        @Index(name = "idx_user_patient_patient", columnList = "patient_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserPatient implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * User who has access to this patient record
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Patient record linked to the user
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    /**
     * Type of relationship between user and patient
     * Examples: SELF, PARENT, CHILD, SPOUSE, GUARDIAN, OTHER
     */
    @Column(name = "relation_type", nullable = false, length = 20)
    private String relationType;

    /**
     * Timestamp when the link was created
     */
    @Column(name = "linked_at", nullable = false, updatable = false)
    private LocalDateTime linkedAt;

    @PrePersist
    protected void onCreate() {
        if (linkedAt == null) {
            linkedAt = LocalDateTime.now();
        }
    }
}
