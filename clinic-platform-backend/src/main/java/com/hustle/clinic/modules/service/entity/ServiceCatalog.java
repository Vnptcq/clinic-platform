package com.hustle.clinic.modules.service.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.service.enums.ServiceStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * ServiceCatalog entity - Master service catalog
 * 
 * CRITICAL RULES:
 * - Service INACTIVE cannot be used in MedicalRecord
 * - Service is_controlled = true: Only Doctor can prescribe
 * - Must have at least 1 valid ServicePrice
 */
@Entity
@Table(name = "service_catalogs", indexes = {
    @Index(name = "idx_service_catalogs_clinic_id", columnList = "clinic_id"),
    @Index(name = "idx_service_catalogs_category_id", columnList = "category_id"),
    @Index(name = "idx_service_catalogs_code", columnList = "code"),
    @Index(name = "idx_service_catalogs_status", columnList = "status")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCatalog extends AuditableEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotNull(message = "Category is required")
    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @NotBlank(message = "Code is required")
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "unit", length = 50)
    private String unit; // lần, ca, test, viên

    @Column(name = "is_controlled")
    private Boolean isControlled = false; // Requires doctor authorization

    @Column(name = "requires_doctor")
    private Boolean requiresDoctor = true;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ServiceStatus status;

    /**
     * Check if service is active and can be used
     */
    public boolean isActive() {
        return ServiceStatus.ACTIVE.equals(status);
    }

    /**
     * Check if service requires doctor authorization
     */
    public boolean needsDoctorAuth() {
        return Boolean.TRUE.equals(isControlled);
    }
}
