package com.hustle.clinic.modules.appointment.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.appointment.enums.QueueStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Queue entity - represents patient queue after check-in
 * Business rules:
 * - Queue is created ONLY after appointment status is CHECKED_IN
 * - queue_number is sequential per day per clinic (resets daily)
 * - Format: Q-001, Q-002, Q-003 per clinic per day
 */
@Entity
@Table(name = "queues", indexes = {
    @Index(name = "idx_queues_clinic_id", columnList = "clinic_id"),
    @Index(name = "idx_queues_appointment_id", columnList = "appointment_id"),
    @Index(name = "idx_queues_date", columnList = "queue_date"),
    @Index(name = "idx_queues_status", columnList = "status"),
    @Index(name = "idx_queues_clinic_date_number", columnList = "clinic_id, queue_date, queue_number", unique = true)
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Queue extends AuditableEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Appointment is required")
    @Column(name = "appointment_id", nullable = false, unique = true)
    private UUID appointmentId;

    @NotNull(message = "Queue date is required")
    @Column(name = "queue_date", nullable = false)
    private LocalDate queueDate;

    @NotNull(message = "Queue number is required")
    @Min(value = 1, message = "Queue number must be at least 1")
    @Column(name = "queue_number", nullable = false)
    private Integer queueNumber;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private QueueStatus status = QueueStatus.WAITING;

    @Column(name = "called_at")
    private java.time.LocalDateTime calledAt;

    @Column(name = "serving_started_at")
    private java.time.LocalDateTime servingStartedAt;

    @Column(name = "completed_at")
    private java.time.LocalDateTime completedAt;

    @Column(name = "skipped_at")
    private java.time.LocalDateTime skippedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Get formatted queue number (e.g., Q-001)
     */
    public String getFormattedQueueNumber() {
        return String.format("Q-%03d", queueNumber);
    }
}
