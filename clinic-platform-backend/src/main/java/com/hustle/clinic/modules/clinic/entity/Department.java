package com.hustle.clinic.modules.clinic.entity;

import com.hustle.clinic.common.entity.AuditableEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a department within a clinic.
 * Departments organize clinic operations and staff assignments.
 */
@Entity
@Table(name = "departments", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_dept_code_clinic", columnNames = {"code", "clinic_id"})
    },
    indexes = {
        @Index(name = "idx_dept_clinic", columnList = "clinic_id"),
        @Index(name = "idx_dept_code", columnList = "code")
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Department extends AuditableEntity {
    
    /**
     * Department name
     */
    @Column(nullable = false, length = 200)
    private String name;
    
    /**
     * Department code (unique per clinic)
     */
    @Column(nullable = false, length = 50)
    private String code;
    
    /**
     * Parent clinic reference
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dept_clinic"))
    private Clinic clinic;
    
    /**
     * Description of department's purpose
     */
    @Column(length = 500)
    private String description;
}
