package com.hustle.clinic.modules.clinic.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.common.enums.Status;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a clinic (tenant) in the system.
 * This is the top-level entity for multi-tenant data isolation.
 * All business entities must reference clinic_id for proper scoping.
 */
@Entity
@Table(name = "clinics", indexes = {
    @Index(name = "idx_clinic_code", columnList = "code", unique = true),
    @Index(name = "idx_clinic_status", columnList = "status")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Clinic extends AuditableEntity {
    
    /**
     * Clinic display name
     */
    @Column(nullable = false, length = 200)
    private String name;
    
    /**
     * Unique human-readable clinic code
     * Used for identification and API filtering
     */
    @Column(nullable = false, unique = true, length = 50)
    private String code;
    
    /**
     * Clinic physical address
     */
    @Column(length = 500)
    private String address;
    
    /**
     * Primary contact phone number
     */
    @Column(length = 20)
    private String phone;
    
    /**
     * Primary contact email
     */
    @Column(length = 100)
    private String email;
    
    /**
     * Clinic operational status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;
    
    /**
     * Pre-persist callback to set default status
     */
    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = Status.ACTIVE;
        }
    }
}
