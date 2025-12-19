package com.hustle.clinic.modules.staff.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Represents a recurring work shift for staff.
 * Defines when staff members are available for work.
 * 
 * IMPORTANT: WorkShift is for availability planning only.
 * It does NOT have a foreign key to Appointment.
 * Appointments reference staff directly, not through shifts.
 */
@Entity
@Table(name = "work_shifts",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_shift_staff_day_time", 
            columnNames = {"staff_id", "day_of_week", "start_time"})
    },
    indexes = {
        @Index(name = "idx_shift_staff", columnList = "staff_id"),
        @Index(name = "idx_shift_clinic", columnList = "clinic_id"),
        @Index(name = "idx_shift_day", columnList = "day_of_week")
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WorkShift extends AuditableEntity {
    
    /**
     * Staff member for this shift
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", nullable = false, foreignKey = @ForeignKey(name = "fk_shift_staff"))
    private Staff staff;
    
    /**
     * Clinic reference for filtering
     * Denormalized for query performance
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_shift_clinic"))
    private Clinic clinic;
    
    /**
     * Day of the week for this shift
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private DayOfWeek dayOfWeek;
    
    /**
     * Shift start time
     */
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    /**
     * Shift end time
     */
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    /**
     * Optional notes about this shift
     */
    @Column(length = 500)
    private String notes;
    
    /**
     * Validates that end time is after start time
     */
    @PrePersist
    @PreUpdate
    protected void validateTimes() {
        if (endTime != null && startTime != null && !endTime.isAfter(startTime)) {
            throw new IllegalStateException("End time must be after start time");
        }
    }
}
