package com.hustle.clinic.modules.staff.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.common.enums.StaffType;
import com.hustle.clinic.modules.auth.entity.User;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import com.hustle.clinic.modules.clinic.entity.Department;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Base staff entity representing clinic employee assignment.
 * Uses Single Table Inheritance for specializations (Doctor, Nurse).
 * 
 * IMPORTANT: Staff is NOT an authentication entity.
 * Staff represents a business relationship between User and Clinic.
 * One user can be staff at multiple clinics.
 */
@Entity
@Table(name = "staff",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_staff_user_clinic", columnNames = {"user_id", "clinic_id"})
    },
    indexes = {
        @Index(name = "idx_staff_user", columnList = "user_id"),
        @Index(name = "idx_staff_clinic", columnList = "clinic_id"),
        @Index(name = "idx_staff_dept", columnList = "department_id"),
        @Index(name = "idx_staff_type", columnList = "staff_type"),
        @Index(name = "idx_staff_status", columnList = "employment_status")
    }
)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "staff_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Staff extends AuditableEntity {
    
    /**
     * Reference to system user (authentication entity)
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_staff_user"))
    private User user;
    
    /**
     * Clinic where this staff assignment exists
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_staff_clinic"))
    private Clinic clinic;
    
    /**
     * Primary department assignment
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", foreignKey = @ForeignKey(name = "fk_staff_department"))
    private Department department;
    
    /**
     * Staff type (discriminator column)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "staff_type", nullable = false, insertable = false, updatable = false, length = 20)
    private StaffType staffType;
    
    /**
     * Employment status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status", nullable = false, length = 20)
    private EmploymentStatus employmentStatus;
    
    /**
     * Employee ID (unique per clinic)
     */
    @Column(name = "employee_id", length = 50)
    private String employeeId;
    
    /**
     * Job title or position
     */
    @Column(name = "job_title", length = 200)
    private String jobTitle;
    
    /**
     * Hire date
     */
    @Column(name = "hire_date")
    private java.time.LocalDate hireDate;
    
    /**
     * Termination date (if applicable)
     */
    @Column(name = "termination_date")
    private java.time.LocalDate terminationDate;
    
    /**
     * Pre-persist callback to set default status
     */
    @PrePersist
    protected void onCreate() {
        if (employmentStatus == null) {
            employmentStatus = EmploymentStatus.ACTIVE;
        }
    }
}
