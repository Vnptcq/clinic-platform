package com.hustle.clinic.modules.service.entity;

import com.hustle.clinic.common.entity.AuditableEntity;
import com.hustle.clinic.modules.service.enums.ServiceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * ServiceCategory entity - Categories for service classification
 */
@Entity
@Table(name = "service_categories", indexes = {
    @Index(name = "idx_service_categories_clinic_id", columnList = "clinic_id"),
    @Index(name = "idx_service_categories_code", columnList = "code"),
    @Index(name = "idx_service_categories_type", columnList = "service_type")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCategory extends AuditableEntity {

    @NotNull(message = "Clinic is required")
    @Column(name = "clinic_id", nullable = false)
    private UUID clinicId;

    @NotBlank(message = "Code is required")
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull(message = "Service type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false, length = 30)
    private ServiceType serviceType;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
