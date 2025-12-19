package com.hustle.clinic.modules.staff.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Doctor specialization of Staff.
 * Contains doctor-specific fields like license and specialization.
 */
@Entity
@DiscriminatorValue("DOCTOR")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Doctor extends Staff {
    
    /**
     * Medical license number
     */
    @Column(name = "license_number", length = 100)
    private String licenseNumber;
    
    /**
     * Medical specialization (e.g., Cardiology, Pediatrics)
     */
    @Column(name = "specialization", length = 200)
    private String specialization;
    
    /**
     * Years of medical experience
     */
    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;
    
    /**
     * Medical school or education background
     */
    @Column(name = "education", length = 500)
    private String education;
}
