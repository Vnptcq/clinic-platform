package com.hustle.clinic.modules.clinic.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.hustle.clinic.common.enums.Status;
import com.hustle.clinic.modules.clinic.entity.Clinic;

/**
 * Repository for Clinic entity operations
 */
@Repository
public interface ClinicRepository extends JpaRepository<Clinic, UUID> {
    
    /**
     * Find clinic by unique code
     * 
     * @param code Clinic code
     * @return Optional containing clinic if found
     */
    Optional<Clinic> findByCode(String code);
    
    /**
     * Find all active clinics (excluding soft-deleted)
     * 
     * @return List of active clinics
     */
    @Query("SELECT c FROM Clinic c WHERE c.deletedAt IS NULL AND c.status = :status ORDER BY c.name")
    List<Clinic> findAllByStatus(Status status);
    
    /**
     * Find all non-deleted clinics
     * 
     * @return List of all clinics
     */
    @Query("SELECT c FROM Clinic c WHERE c.deletedAt IS NULL ORDER BY c.name")
    List<Clinic> findAllActive();
    
    /**
     * Check if clinic code already exists
     * 
     * @param code Clinic code
     * @return true if code exists
     */
    boolean existsByCode(String code);
}
