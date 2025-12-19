package com.hustle.clinic.modules.staff.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * Nurse specialization of Staff.
 * Contains nurse-specific fields like certification and level.
 */
@Entity
@DiscriminatorValue("NURSE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Nurse extends Staff {
    
    /**
     * Nursing certification (e.g., RN, LPN, CNA)
     */
    @Column(name = "certification", length = 100)
    private String certification;
    
    /**
     * Nursing level or grade
     */
    @Column(name = "nurse_level", length = 50)
    private String level;
    
    /**
     * Specialized nursing areas (e.g., ICU, Pediatric)
     */
    @Column(name = "specialization", length = 200)
    private String specialization;
}
