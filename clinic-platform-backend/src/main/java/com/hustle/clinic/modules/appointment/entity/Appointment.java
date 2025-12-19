package com.hustle.clinic.modules.appointment.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Appointment entity - represents scheduled patient appointments
 * Business rules:
 * - Must be scoped to a clinic
 * - Doctor must have specialization (not Nurse)
 * - No overlapping appointments for same doctor
 * - No overlapping appointments for same room
 * - Appointment times must not conflict with each other
 */
@Entity
@Table(name = "appointments", indexes = {
    @Index(name = "idx_appointments_clinic_id", columnList = "clinic_id"),
    @Index(name = "idx_appointments_patient_id", columnList = "patient_id"),
    @Index(name = "idx_appointments_doctor_id", columnList = "doctor_id"),
    @Index(name = "idx_appointments_room_id", columnList = "room_id"),
    @Index(name = "idx_appointments_date", columnList = "appointment_date"),
    @Index(name = "idx_appointments_status", columnList = "status"),
    @Index(name = "idx_appointments_doctor_date_time", columnList = "doctor_id, appointment_date, start_time, end_time")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Appointment extends AuditableEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Patient is required")
    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @NotNull(message = "Doctor is required")
    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId;

    @Column(name = "room_id")
    private UUID roomId;

    @NotNull(message = "Appointment date is required")
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "checked_in_at")
    private java.time.LocalDateTime checkedInAt;

    @Column(name = "started_at")
    private java.time.LocalDateTime startedAt;

    @Column(name = "completed_at")
    private java.time.LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private java.time.LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;
}
