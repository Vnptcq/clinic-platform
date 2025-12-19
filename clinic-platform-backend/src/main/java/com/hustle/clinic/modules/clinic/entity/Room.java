package com.hustle.clinic.modules.clinic.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a room within a department.
 * Rooms are used for appointments, examinations, and medical procedures.
 */
@Entity
@Table(name = "rooms", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_room_number_dept", columnNames = {"room_number", "department_id"})
    },
    indexes = {
        @Index(name = "idx_room_dept", columnList = "department_id"),
        @Index(name = "idx_room_clinic", columnList = "clinic_id"),
        @Index(name = "idx_room_number", columnList = "room_number")
    }
)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Room extends AuditableEntity {
    
    /**
     * Room display name
     */
    @Column(nullable = false, length = 200)
    private String name;
    
    /**
     * Room number (unique per department)
     */
    @Column(name = "room_number", nullable = false, length = 50)
    private String roomNumber;
    
    /**
     * Parent department reference
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_department"))
    private Department department;
    
    /**
     * Clinic reference for direct filtering
     * Denormalized for query performance
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_room_clinic"))
    private Clinic clinic;
    
    /**
     * Room description or purpose
     */
    @Column(length = 500)
    private String description;
    
    /**
     * Room capacity (number of beds/stations)
     */
    @Column
    private Integer capacity;
}
